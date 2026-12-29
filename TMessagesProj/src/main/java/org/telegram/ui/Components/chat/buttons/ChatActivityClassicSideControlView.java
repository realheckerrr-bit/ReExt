package org.telegram.ui.Components.chat.buttons;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.Gravity;
import android.widget.FrameLayout;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.ui.ActionBar.SimpleTextView;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.CounterView;
import org.telegram.ui.Components.LayoutHelper;

// ReExt9 classic: standalone solid 42dp side control with a 46dp shadow/icon frame
// (46x61 mention/reactions/poll frame, 66x61 page-down/search frame).
@SuppressLint("ViewConstructor")
public class ChatActivityClassicSideControlView extends FrameLayout {
    public static final int INNER_SIZE = 46;
    public static final int OUTER_HEIGHT = 61;
    public static final int NARROW_WIDTH = 46;
    public static final int WIDE_WIDTH = 66;

    private final Theme.ResourcesProvider resourcesProvider;
    private final ChatActivityBlurredRoundButton buttonView;
    private CounterView counterView;
    private SimpleTextView textBadge;
    private boolean textBadgeMode;
    private boolean reversedCounter;
    private @Nullable Runnable counterAnimationListener;

    public ChatActivityClassicSideControlView(@NonNull Context context,
                                              Theme.ResourcesProvider resourcesProvider,
                                              @DrawableRes int iconRes,
                                              int iconSize) {
        super(context);
        this.resourcesProvider = resourcesProvider;
        buttonView = ChatActivityBlurredRoundButton.createClassicCircle(context, resourcesProvider, iconRes, iconSize);
        buttonView.setIconPadding(dp(2));
        addView(buttonView, LayoutHelper.createFrame(INNER_SIZE, INNER_SIZE, Gravity.CENTER_HORIZONTAL | Gravity.BOTTOM));
    }

    // Classic mention control uses the flat 23dp SimpleTextView badge instead of an animated CounterView.
    public void useTextBadge() {
        textBadgeMode = true;
    }

    public void setOnCounterAnimationListener(@Nullable Runnable listener) {
        counterAnimationListener = listener;
    }

    public void reverseCounter() {
        reversedCounter = true;
        if (counterView != null) {
            counterView.setReverse(true);
        }
    }

    public void setCount(int count, boolean animated) {
        if (textBadgeMode) {
            if (textBadge == null) {
                textBadge = new SimpleTextView(getContext());
                textBadge.setVisibility(INVISIBLE);
                textBadge.setTypeface(AndroidUtilities.bold());
                textBadge.setTextSize(13);
                textBadge.setGravity(Gravity.CENTER);
                textBadge.setMinWidth(dp(23));
                textBadge.setPadding(dp(8), dp(1), dp(8), 0);
                addView(textBadge, LayoutHelper.createFrame(LayoutHelper.WRAP_CONTENT, 23, Gravity.TOP | Gravity.CENTER_HORIZONTAL));
                applyTextBadgeColors();
            }
            textBadge.setText(String.valueOf(Math.max(0, count)));
            textBadge.setVisibility(count > 0 ? VISIBLE : INVISIBLE);
            return;
        }
        if (counterView == null) {
            counterView = new CounterView(getContext(), resourcesProvider) {
                @Override
                public void invalidate() {
                    if (isInOutAnimation() && counterAnimationListener != null) {
                        counterAnimationListener.run();
                    }
                    super.invalidate();
                }
            };
            counterView.setReverse(reversedCounter);
            addView(counterView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, 28, Gravity.TOP | Gravity.LEFT));
        }
        counterView.setCount(count, animated);
    }

    public float getCounterEnterProgress() {
        return counterView != null ? counterView.getEnterProgress() : 0f;
    }

    public void showLoading(boolean loading, boolean animated) {
        buttonView.showLoading(loading, animated);
    }

    public void showLoading(boolean loading, boolean animated, float size, float thickness, float amplitude, float wavelength, float wavespeed) {
        buttonView.showLoading(loading, animated, size, thickness, amplitude, wavelength, wavespeed);
    }

    @Override
    public void setEnabled(boolean enabled) {
        setEnabled(enabled, false);
    }

    public void setEnabled(boolean enabled, boolean animated) {
        super.setEnabled(enabled);
        buttonView.setEnabled(enabled, animated);
    }

    public void reverseIconByY() {
        buttonView.reverseIconByY();
    }

    private void applyTextBadgeColors() {
        if (textBadge == null) {
            return;
        }
        textBadge.setTextColor(Theme.getColor(Theme.key_chat_goDownButtonCounter, resourcesProvider));
        textBadge.setBackgroundDrawable(Theme.createRoundRectDrawable(
            dp(11.5f),
            Theme.getColor(Theme.key_chat_goDownButtonCounterBackground, resourcesProvider)
        ));
    }

    public void updateColors() {
        buttonView.updateColors();
        if (counterView != null) {
            counterView.invalidate();
        }
        applyTextBadgeColors();
        if (textBadge != null) {
            textBadge.invalidate();
        }
    }
}
