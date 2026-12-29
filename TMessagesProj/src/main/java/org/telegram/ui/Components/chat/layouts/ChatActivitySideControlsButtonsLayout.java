package org.telegram.ui.Components.chat.layouts;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.AndroidUtilities.lerp;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.FrameLayout;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.CubicBezierInterpolator;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.ScaleStateListAnimator;
import org.telegram.ui.Components.blur3.BlurredBackgroundDrawableViewFactory;
import org.telegram.ui.Components.blur3.drawable.color.BlurredBackgroundColorProvider;
import org.telegram.ui.Components.chat.buttons.ChatActivityBlurredRoundPageDownButton;
import org.telegram.ui.Components.chat.buttons.ChatActivityClassicSideControlView;

import me.vkryl.android.animator.BoolAnimator;
import me.vkryl.android.animator.FactorAnimator;

@SuppressLint("ViewConstructor")
public class ChatActivitySideControlsButtonsLayout extends FrameLayout implements FactorAnimator.Target {
    public static final int BUTTON_ATTACH = 0;
    public static final int BUTTON_PAGE_DOWN = 1;
    public static final int BUTTON_MENTION = 2;
    public static final int BUTTON_REACTIONS = 3;
    public static final int BUTTON_POLL_VOTES = 4;
    public static final int BUTTON_SEARCH_DOWN = 5;
    public static final int BUTTON_SEARCH_UP = 6;

    private static final int BUTTONS_COUNT = 7;

    private static final int ANIMATOR_ID_VISIBILITY = 1;

    private static final @DrawableRes int[] buttonIcons = new int[] {
        R.drawable.msg_input_attach2,
        R.drawable.pagedown,
        R.drawable.mentionbutton,
        R.drawable.reactionbutton,
        R.drawable.menu_poll_notify,
        R.drawable.pagedown,
        R.drawable.pagedown
    };

    private final String[] buttonDescriptions = new String[] {
        LocaleController.getString(R.string.AttachMenu),
        LocaleController.getString(R.string.AccDescrPageDown),
        LocaleController.getString(R.string.AccDescrMentionDown),
        LocaleController.getString(R.string.AccDescrReactionMentionDown),
        LocaleController.getString(R.string.AccDescrPollVotesMentionDown),
        LocaleController.getString(R.string.AccDescrSearchPrev),
        LocaleController.getString(R.string.AccDescrSearchNext)
    };

    private final Theme.ResourcesProvider resourcesProvider;
    private final BlurredBackgroundColorProvider colorProvider;
    private final BlurredBackgroundDrawableViewFactory blurredBackgroundDrawableViewFactory;
    private final ButtonHolder[] buttonHolders = new ButtonHolder[BUTTONS_COUNT];
    private final ButtonPendingState[] pendingStates = new ButtonPendingState[BUTTONS_COUNT];

    private ButtonOnClickListener onClickListener;
    private ButtonOnLongClickListener onLongClickListener;

    public ChatActivitySideControlsButtonsLayout(@NonNull Context context,
                                            Theme.ResourcesProvider resourcesProvider,
                                            BlurredBackgroundColorProvider colorProvider,
                                            BlurredBackgroundDrawableViewFactory blurredBackgroundDrawableViewFactory) {
        super(context);
        this.blurredBackgroundDrawableViewFactory = blurredBackgroundDrawableViewFactory;
        this.colorProvider = colorProvider;
        this.resourcesProvider = resourcesProvider;
        setClipChildren(false);
        setClipToPadding(false);
    }

    private int gravity = Gravity.LEFT | Gravity.BOTTOM;
    public void setGravity(int gravity) {
        this.gravity = gravity;
    }

    public void setOnClickListener(ButtonOnClickListener onClickListener) {
        this.onClickListener = onClickListener;
    }

    public void setOnLongClickListener(ButtonOnLongClickListener onLongClickListener) {
        this.onLongClickListener = onLongClickListener;
    }

    public boolean getButtonLocationInWindow(final int buttonId, int[] loc) {
        final ButtonHolder holder = buttonHolders[buttonId];
        if (holder != null) {
            holder.button.getLocationInWindow(loc);
            return true;
        }
        return false;
    }

    public void updateColors() {
        for (ButtonHolder holder : buttonHolders) {
            if (holder == null) {
                continue;
            }
            if (holder.attachButton != null) {
                holder.attachButton.updateColors();
            } else if (holder.classicButton != null) {
                holder.classicButton.updateColors();
            }
        }
    }

    public void showButton(final int buttonId, boolean show, boolean animated) {
        if (buttonHolders[buttonId] == null && !show) {
            return;
        }

        final ButtonHolder holder = getOrCreateButtonHolder(buttonId);
        holder.visibilityAnimator.setValue(show, animated);
    }

    public void setButtonCount(final int buttonId, int count, boolean animated) {
        getOrCreatePendingState(buttonId).count = count;
        final ButtonHolder holder = buttonHolders[buttonId];
        if (holder != null) {
            if (holder.classicButton != null) {
                holder.classicButton.setCount(count, animated);
            } else if (holder.attachButton != null) {
                holder.attachButton.setCount(count, animated);
            }
            checkButtonsPositionsAndVisibility();
        }
    }

    public void setButtonLoading(final int buttonId, boolean loading, boolean animated) {
        getOrCreatePendingState(buttonId).loading = loading;
        final ButtonHolder holder = buttonHolders[buttonId];
        if (holder != null) {
            if (holder.classicButton != null) {
                holder.classicButton.showLoading(loading, animated);
            } else if (holder.attachButton != null) {
                holder.attachButton.showLoading(loading, animated);
            }
        }
    }

    public boolean isButtonVisible(final int buttonId) {
        final ButtonHolder holder = getButtonHolder(buttonId);

        return holder != null && holder.visibilityAnimator.getValue();
    }

    public void setButtonEnabled(final int buttonId, boolean enabled, boolean animated) {
        getOrCreatePendingState(buttonId).enabled = enabled;
        final ButtonHolder holder = buttonHolders[buttonId];
        if (holder != null) {
            if (holder.classicButton != null) {
                holder.classicButton.setEnabled(enabled, animated);
            } else if (holder.attachButton != null) {
                holder.attachButton.setEnabled(enabled, animated);
            }
        }
    }

    public void updateButtonPositions() {
        checkButtonsPositionsAndVisibility();
    }

    @Override
    public void onFactorChanged(int id, float factor, float fraction, FactorAnimator callee) {
        final int animatorId = id & 0xFFFF;
        if (animatorId == ANIMATOR_ID_VISIBILITY) {
            checkButtonsPositionsAndVisibility();
        }
    }

    private float getButtonVisibility(int buttonId) {
        final ButtonHolder holder = getButtonHolder(buttonId);
        return holder != null ? holder.visibilityAnimator.getFloatValue() : 0f;
    }

    private float getPageDownCounterProgress() {
        final ButtonHolder holder = getButtonHolder(BUTTON_PAGE_DOWN);
        return holder != null && holder.classicButton != null ? holder.classicButton.getCounterEnterProgress() : 0f;
    }

    private void checkButtonsPositionsAndVisibility() {
        final float attachVisibility = getButtonVisibility(BUTTON_ATTACH);
        final float attachOffset = dp(54) * attachVisibility;
        final float pageDownVisibility = getButtonVisibility(BUTTON_PAGE_DOWN);
        final float mentionVisibility = getButtonVisibility(BUTTON_MENTION);
        final float reactionsVisibility = getButtonVisibility(BUTTON_REACTIONS);
        final float pollVotesVisibility = getButtonVisibility(BUTTON_POLL_VOTES);
        final float searchDownVisibility = getButtonVisibility(BUTTON_SEARCH_DOWN);
        final float searchUpVisibility = getButtonVisibility(BUTTON_SEARCH_UP);
        final float counterProgress = getPageDownCounterProgress();

        for (int buttonId = 0; buttonId < buttonHolders.length; buttonId++) {
            final ButtonHolder holder = buttonHolders[buttonId];
            if (holder == null) {
                continue;
            }

            final float visibility = holder.visibilityAnimator.getFloatValue();
            setVisibilityIfChanged(holder, visibility > 0 ? VISIBLE : GONE);

            if (buttonId == BUTTON_ATTACH) {
                setAlphaIfChanged(holder, visibility);
                final float scale = lerp(0.7f, 1f, visibility);
                setScaleIfChanged(holder, scale);
                setTranslationYIfChanged(holder, 0);
                continue;
            }

            final float translationY;
            switch (buttonId) {
                case BUTTON_PAGE_DOWN:
                    translationY = -attachOffset + dp(100) * (1f - pageDownVisibility);
                    break;
                case BUTTON_MENTION:
                    translationY = -attachOffset + dp(100) * (1f - mentionVisibility)
                        - (dp(72) * pageDownVisibility) * mentionVisibility;
                    break;
                case BUTTON_REACTIONS:
                    translationY = -attachOffset + dp(100) * (1f - reactionsVisibility)
                        - ((dp(50) + dp(22) * counterProgress) * pageDownVisibility + dp(72) * mentionVisibility) * reactionsVisibility;
                    break;
                case BUTTON_POLL_VOTES:
                    translationY = -attachOffset + dp(100) * (1f - pollVotesVisibility)
                        - ((dp(50) + dp(22) * counterProgress) * pageDownVisibility
                            + dp(72) * mentionVisibility
                            + dp(72) * reactionsVisibility) * pollVotesVisibility;
                    break;
                case BUTTON_SEARCH_DOWN:
                    translationY = -attachOffset + dp(100) * (1f - searchDownVisibility);
                    break;
                case BUTTON_SEARCH_UP:
                    translationY = -attachOffset - dp(51.33f) * searchUpVisibility
                        + dp(100) * (1f - searchUpVisibility);
                    break;
                default:
                    translationY = 0;
                    break;
            }
            setTranslationYIfChanged(holder, translationY);
        }
    }

    private static void setVisibilityIfChanged(ButtonHolder holder, int visibility) {
        if (holder.lastVisibility != visibility) {
            holder.lastVisibility = visibility;
            holder.button.setVisibility(visibility);
        }
    }

    private static void setTranslationYIfChanged(ButtonHolder holder, float translationY) {
        if (Float.isNaN(holder.lastTranslationY) || Math.abs(holder.lastTranslationY - translationY) > 0.01f) {
            holder.lastTranslationY = translationY;
            holder.button.setTranslationY(translationY);
        }
    }

    private static void setAlphaIfChanged(ButtonHolder holder, float alpha) {
        if (Float.isNaN(holder.lastAlpha) || Math.abs(holder.lastAlpha - alpha) > 0.001f) {
            holder.lastAlpha = alpha;
            holder.button.setAlpha(alpha);
        }
    }

    private static void setScaleIfChanged(ButtonHolder holder, float scale) {
        if (Float.isNaN(holder.lastScale) || Math.abs(holder.lastScale - scale) > 0.001f) {
            holder.lastScale = scale;
            holder.button.setScaleX(scale);
            holder.button.setScaleY(scale);
        }
    }

    private ButtonPendingState getOrCreatePendingState(final int buttonId) {
        if (pendingStates[buttonId] == null) {
            pendingStates[buttonId] = new ButtonPendingState();
        }
        return pendingStates[buttonId];
    }

    @Nullable
    private ButtonHolder getButtonHolder(final int buttonId) {
        if (buttonId < 0 || buttonId >= buttonHolders.length) {
            return null;
        }

        return buttonHolders[buttonId];
    }

    private ButtonHolder getOrCreateButtonHolder(final int buttonId) {
        if (buttonHolders[buttonId] == null) {
            final boolean isAttach = buttonId == BUTTON_ATTACH;

            final BoolAnimator visibilityAnimator;
            if (isAttach) {
                visibilityAnimator = new BoolAnimator(
                    (buttonId << 16) | ANIMATOR_ID_VISIBILITY, this,
                    CubicBezierInterpolator.EASE_OUT_QUINT,
                    300
                );
            } else {
                visibilityAnimator = new BoolAnimator(
                    (buttonId << 16) | ANIMATOR_ID_VISIBILITY, this,
                    new AccelerateDecelerateInterpolator(),
                    200
                );
            }

            final View button;
            final ChatActivityBlurredRoundPageDownButton attachButton;
            final ChatActivityClassicSideControlView classicButton;
            if (isAttach) {
                attachButton = ChatActivityBlurredRoundPageDownButton.createFlat(
                    getContext(),
                    50, 32,
                    resourcesProvider,
                    buttonIcons[buttonId],
                    Theme.key_chat_messagePanelIcons
                );
                attachButton.setPivotX(dp(25));
                attachButton.setPivotY(dp(33));
                addView(attachButton, LayoutHelper.createFrame(50, 58, gravity));
                button = attachButton;
                classicButton = null;
            } else {
                classicButton = new ChatActivityClassicSideControlView(
                    getContext(),
                    resourcesProvider,
                    buttonIcons[buttonId],
                    ChatActivityClassicSideControlView.INNER_SIZE
                );
                if (buttonId == BUTTON_MENTION) {
                    classicButton.useTextBadge();
                }
                if (buttonId == BUTTON_SEARCH_UP) {
                    classicButton.reverseIconByY();
                }
                if (buttonId == BUTTON_PAGE_DOWN) {
                    classicButton.reverseCounter();
                    classicButton.setOnCounterAnimationListener(this::checkButtonsPositionsAndVisibility);
                    ScaleStateListAnimator.apply(classicButton, .13f, 2f);
                } else if (buttonId == BUTTON_SEARCH_UP || buttonId == BUTTON_SEARCH_DOWN) {
                    ScaleStateListAnimator.apply(classicButton, .12f, 2f);
                }
                final boolean wide = buttonId == BUTTON_PAGE_DOWN
                    || buttonId == BUTTON_SEARCH_UP
                    || buttonId == BUTTON_SEARCH_DOWN;
                final int width = wide ? ChatActivityClassicSideControlView.WIDE_WIDTH : ChatActivityClassicSideControlView.NARROW_WIDTH;
                final int rightMargin = wide ? -5 : 5;
                addView(classicButton, LayoutHelper.createFrame(
                    width,
                    ChatActivityClassicSideControlView.OUTER_HEIGHT,
                    Gravity.RIGHT | Gravity.BOTTOM,
                    0, 0, rightMargin, 0
                ));
                button = classicButton;
                attachButton = null;
            }

            button.setVisibility(GONE);
            button.setContentDescription(buttonDescriptions[buttonId]);
            button.setOnClickListener(v -> {
                if (onClickListener != null) {
                    onClickListener.onClick(buttonId, v);
                }
            });
            button.setOnLongClickListener(v -> {
                if (onLongClickListener != null) {
                    return onLongClickListener.onLongClick(buttonId, v);
                }
                return false;
            });

            final ButtonHolder holder = new ButtonHolder(button, visibilityAnimator, attachButton, classicButton);
            buttonHolders[buttonId] = holder;

            final ButtonPendingState pending = pendingStates[buttonId];
            if (pending != null) {
                if (attachButton != null) {
                    attachButton.setCount(pending.count, false);
                } else {
                    classicButton.setCount(pending.count, false);
                }
                visibilityAnimator.setValue(false, false);
                if (attachButton != null) {
                    attachButton.showLoading(pending.loading, false);
                    attachButton.setEnabled(pending.enabled, false);
                } else {
                    classicButton.showLoading(pending.loading, false);
                    classicButton.setEnabled(pending.enabled, false);
                }
            }

            checkButtonsPositionsAndVisibility();
        }

        return buttonHolders[buttonId];
    }

    @Override
    public boolean hasOverlappingRendering() {
        return false;
    }

    private static class ButtonHolder {
        public final View button;
        public final BoolAnimator visibilityAnimator;
        public final @Nullable ChatActivityBlurredRoundPageDownButton attachButton;
        public final @Nullable ChatActivityClassicSideControlView classicButton;
        private float lastTranslationY = Float.NaN;
        private float lastAlpha = Float.NaN;
        private float lastScale = Float.NaN;
        private int lastVisibility = -1;

        private ButtonHolder(View button,
                             BoolAnimator visibilityAnimator,
                             @Nullable ChatActivityBlurredRoundPageDownButton attachButton,
                             @Nullable ChatActivityClassicSideControlView classicButton) {
            this.button = button;
            this.visibilityAnimator = visibilityAnimator;
            this.attachButton = attachButton;
            this.classicButton = classicButton;
        }
    }

    private static class ButtonPendingState {
        public int count = 0;
        public boolean loading = false;
        public boolean enabled = true;
    }
}
