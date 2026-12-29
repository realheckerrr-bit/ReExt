package org.telegram.ui.Components.chat.buttons;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.AndroidUtilities.lerp;

import android.content.Context;
import android.graphics.BlendMode;
import android.graphics.BlendModeColorFilter;
import android.graphics.Canvas;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.ImageView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.exteragram.messenger.ExteraConfig;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ActionBar.ThemeBind;
import org.telegram.ui.Components.CircularProgressDrawable;
import org.telegram.ui.Components.CombinedDrawable;
import org.telegram.ui.Components.CubicBezierInterpolator;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.blur3.BlurredBackgroundDrawableViewFactory;
import org.telegram.ui.Components.blur3.drawable.BlurredBackgroundDrawable;
import org.telegram.ui.Components.blur3.drawable.color.BlurredBackgroundColorProvider;

import me.vkryl.android.animator.BoolAnimator;
import me.vkryl.android.animator.FactorAnimator;

public class ChatActivityBlurredRoundButton extends FrameLayout implements FactorAnimator.Target, Theme.Colorable {
    // [classic] #34: classic round chat buttons are 44dp with a 6dp click margin (56dp touch target).
    public static final int CLICK_ZONE_MARGIN = 6;
    public static final int BUTTON_SIZE = 44;

    public ChatActivityBlurredRoundButton(Context context) {
        super(context);
    }

    private static final int ANIMATOR_ID_LOADING_VISIBILITY = 0;
    private static final int ANIMATOR_ID_IS_ENABLED = 1;

    private final BoolAnimator animatorLoadingVisibility = new BoolAnimator(ANIMATOR_ID_LOADING_VISIBILITY, this, CubicBezierInterpolator.EASE_OUT_QUINT, 320);
    private final BoolAnimator animatorIsEnabled = new BoolAnimator(ANIMATOR_ID_IS_ENABLED, this, CubicBezierInterpolator.EASE_OUT_QUINT, 320, true);

    private @Nullable ImageView imageView;
    private @Nullable ImageView loadingIndicatorView;
    private CircularProgressDrawable loadingIndicatorDrawable;
    private Theme.ResourcesProvider resourcesProvider;
    private int iconColorKey = Theme.key_glass_defaultIcon;
    private boolean flat;
    private int classicCircleSize;

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (backgroundDrawable != null) {
            backgroundDrawable.setBounds(0, 0, w, h);
        }
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        if (backgroundDrawable != null) {
            backgroundDrawable.draw(canvas);
        }
        super.draw(canvas);
    }

    @Override
    protected void dispatchDraw(@NonNull Canvas canvas) {
        super.dispatchDraw(canvas);
    }

    public void setIcon(@DrawableRes int resId) {
        setIcon(resId, 48);
    }
    public void setIcon(@DrawableRes int resId, int size) {
        if (imageView == null) {
            if (resId == 0) {
                return;
            }

            imageView = new ImageView(getContext());
            imageView.setScaleType(ImageView.ScaleType.CENTER);
            addView(imageView, LayoutHelper.createFrame(size, size, Gravity.CENTER));
            checkUi_IconViewVisibility();
        }

        imageView.setImageResource(resId);
    }

    public void setIconPadding(int paddingTop) {
        if (imageView != null) {
            imageView.setPadding(0, paddingTop, 0, 0);
        }
    }

    private float buttonScaleY = 1;
    public void reverseIconByY() {
        buttonScaleY = -1;
        checkUi_IconViewVisibility();
    }

    private int iconColor;

    private int appliedIconColor;

    public void setIconColor(int color) {
        if (imageView == null) {
            return;
        }
        appliedIconColor = color;

        iconColor = color;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            imageView.setColorFilter(new BlendModeColorFilter(color, BlendMode.SRC_IN));
        } else {
            imageView.setColorFilter(new PorterDuffColorFilter(color, PorterDuff.Mode.SRC_IN));
        }
    }

    @Override
    public void setEnabled(boolean enabled) {
        setEnabled(enabled, false);
    }

    public void setEnabled(boolean enabled, boolean animated) {
        super.setEnabled(enabled);
        animatorIsEnabled.setValue(enabled, animated);
    }

    private BlurredBackgroundDrawable backgroundDrawable;
    public void setBlurredBackgroundDrawable(BlurredBackgroundDrawable drawable) {
        backgroundDrawable = drawable;
        if (backgroundDrawable != null) {
            backgroundDrawable.setPadding(dp(CLICK_ZONE_MARGIN));
            backgroundDrawable.setRadius(dp(BUTTON_SIZE / 2f));
        }
    }

    public void showLoading(boolean loading, boolean animated) {
        showLoading(loading, animated, 20, 2, 0.9f, 9, 6);
    }

    public void showLoading(boolean loading, boolean animated, float size, float thickness, float amplitude, float wavelength, float wavespeed) {
        if (loadingIndicatorView == null) {
            if (!loading) {
                return;
            }

            if (ExteraConfig.getNewLoadingStyle()) {
                loadingIndicatorDrawable = new CircularProgressDrawable(AndroidUtilities.dp(size), AndroidUtilities.dp(thickness), 0xFF757575, iconColor);
                loadingIndicatorDrawable.setStyle(CircularProgressDrawable.STYLE_MATERIAL3_PROGRESS_WAVY, getContext());
                loadingIndicatorDrawable.setWavyValues(amplitude, wavelength, wavespeed);
            } else {
                final int loadingColor = classicCircleSize > 0
                    ? Theme.getColor(iconColorKey, resourcesProvider)
                    : 0xFF757575;
                loadingIndicatorDrawable = new CircularProgressDrawable(AndroidUtilities.dp(18), AndroidUtilities.dp(1.7f), loadingColor);
            }
            loadingIndicatorDrawable.setAngleOffset(90);
            loadingIndicatorView = new ImageView(getContext());
            loadingIndicatorView.setBackground(loadingIndicatorDrawable);
            loadingIndicatorView.setVisibility(GONE);

            addView(loadingIndicatorView, LayoutHelper.createFrame(46, 46, Gravity.CENTER));
        }

        if (!animatorLoadingVisibility.getValue() && animatorLoadingVisibility.getFloatValue() == 0) {
            loadingIndicatorDrawable.reset();
        }
        animatorLoadingVisibility.setValue(loading, animated);
    }

    @Override
    public void onFactorChanged(int id, float factor, float fraction, FactorAnimator callee) {
        if (id == ANIMATOR_ID_LOADING_VISIBILITY) {
            checkUi_IconViewVisibility();
            checkUi_LoadingViewVisibility();
        }
        if (id == ANIMATOR_ID_IS_ENABLED) {
            checkUi_IconViewVisibility();
            checkUi_LoadingViewVisibility();
        }
    }
    public static ChatActivityBlurredRoundButton create(
        Context context,
        BlurredBackgroundDrawableViewFactory factory,
        BlurredBackgroundColorProvider colorProvider,
        Theme.ResourcesProvider resourcesProvider
    ) {
        ChatActivityBlurredRoundButton button;

        final int color = Theme.getColor(Theme.key_glass_defaultIcon, resourcesProvider);
        button = new ChatActivityBlurredRoundButton(context);
        button.resourcesProvider = resourcesProvider;
        button.setBlurredBackgroundDrawable(factory.create(button, colorProvider));
        button.setIconColor(color);
        int rad = dp(22);
        int pressedColor = Theme.multAlpha(color, .15f);
        ThemeBind.selectorBackground(button, Theme.createInsetRoundRectDrawable(pressedColor, rad, dp(6)), null, ThemeBind.multAlpha(Theme.key_glass_defaultIcon, .15f), resourcesProvider);

        return button;
    }

    public static ChatActivityBlurredRoundButton create(
        Context context,
        BlurredBackgroundDrawableViewFactory factory,
        BlurredBackgroundColorProvider colorProvider,
        Theme.ResourcesProvider resourcesProvider,
        @DrawableRes int res,
        int iconSize
    ) {
        ChatActivityBlurredRoundButton button;

        final int color = Theme.getColor(Theme.key_glass_defaultIcon, resourcesProvider);
        button = new ChatActivityBlurredRoundButton(context);
        button.resourcesProvider = resourcesProvider;
        button.setBlurredBackgroundDrawable(factory.create(button, colorProvider));
        button.setIcon(res, iconSize);
        button.setIconColor(color);
        int rad = dp(BUTTON_SIZE / 2f);
        int pressedColor = Theme.multAlpha(color, .15f);
        ThemeBind.selectorBackground(button, Theme.createInsetRoundRectDrawable(pressedColor, rad, dp(CLICK_ZONE_MARGIN)), null, ThemeBind.multAlpha(Theme.key_glass_defaultIcon, .15f), resourcesProvider);

        return button;
    }

    // ReExt9 classic: flat inline icon button for the solid channel bar (no glass capsule).
    public static ChatActivityBlurredRoundButton createFlat(
        Context context,
        Theme.ResourcesProvider resourcesProvider
    ) {
        ChatActivityBlurredRoundButton button = new ChatActivityBlurredRoundButton(context);
        button.resourcesProvider = resourcesProvider;
        button.flat = true;
        return button;
    }

    public static ChatActivityBlurredRoundButton createFlat(
        Context context,
        Theme.ResourcesProvider resourcesProvider,
        @DrawableRes int res,
        int iconSize
    ) {
        return createFlat(context, resourcesProvider, res, iconSize, Theme.key_chat_fieldOverlayText);
    }

    public static ChatActivityBlurredRoundButton createFlat(
        Context context,
        Theme.ResourcesProvider resourcesProvider,
        @DrawableRes int res,
        int iconSize,
        int iconColorKey
    ) {
        ChatActivityBlurredRoundButton button = createFlat(context, resourcesProvider);
        button.iconColorKey = iconColorKey;
        button.setIcon(res, iconSize);
        final int color = Theme.getColor(iconColorKey, resourcesProvider);
        button.setIconColor(color);
        final int rippleColor = Theme.multAlpha(color, .10f);
        button.setBackground(Theme.createSelectorDrawable(rippleColor, Theme.RIPPLE_MASK_CIRCLE_20DP));
        return button;
    }

    // ReExt9 classic: 42dp solid circle with floating shadow for page-down/mention side controls.
    public static ChatActivityBlurredRoundButton createClassicCircle(
        Context context,
        Theme.ResourcesProvider resourcesProvider,
        @DrawableRes int res,
        int iconSize
    ) {
        ChatActivityBlurredRoundButton button = new ChatActivityBlurredRoundButton(context);
        button.resourcesProvider = resourcesProvider;
        button.iconColorKey = Theme.key_chat_goDownButtonIcon;
        button.classicCircleSize = dp(42);
        button.setIcon(res, iconSize);
        button.setIconColor(Theme.getColor(Theme.key_chat_goDownButtonIcon, resourcesProvider));
        button.updateClassicCircleBackground();
        return button;
    }

    private void updateClassicCircleBackground() {
        if (classicCircleSize <= 0) {
            return;
        }
        final int circleColor = Theme.getColor(Theme.key_chat_goDownButton, resourcesProvider);
        final int pressedColor = Theme.getColor(Theme.key_listSelector, resourcesProvider);
        Drawable circle;
        if (Build.VERSION.SDK_INT >= 21) {
            circle = Theme.createSimpleSelectorCircleDrawable(classicCircleSize, circleColor, pressedColor);
        } else {
            circle = Theme.createCircleDrawable(classicCircleSize, circleColor);
        }
        Drawable shadow = getContext().getResources().getDrawable(R.drawable.floating_shadow).mutate();
        shadow.setColorFilter(new PorterDuffColorFilter(0xff000000, PorterDuff.Mode.MULTIPLY));
        CombinedDrawable combined = new CombinedDrawable(shadow, circle, 0, 0);
        combined.setIconSize(classicCircleSize, classicCircleSize);
        setBackground(combined);
    }

    @Override
    public void updateColors() {
        if (backgroundDrawable != null) {
            backgroundDrawable.updateColors();
            invalidate();
        }
        if (classicCircleSize > 0) {
            updateClassicCircleBackground();
        }

        final int color = Theme.getColor(iconColorKey, resourcesProvider);
        if (imageView != null && color != appliedIconColor) {
            setIconColor(color);
        }
        if (classicCircleSize > 0 && loadingIndicatorDrawable != null) {
            loadingIndicatorDrawable.setColor(color);
        }
        if (backgroundDrawable != null) {
            int rad = dp(BUTTON_SIZE / 2f);
            int pressedColor = Theme.multAlpha(color, .15f);
            if (getBackground() instanceof RippleDrawable) {
                Theme.setSelectorDrawableColor(getBackground(), pressedColor, true);
            } else {
                setBackground(Theme.createInsetRoundRectDrawable(pressedColor, rad, dp(CLICK_ZONE_MARGIN)));
            }
        } else if (flat && imageView != null) {
            final int rippleColor = Theme.multAlpha(color, .10f);
            if (getBackground() instanceof RippleDrawable) {
                Theme.setSelectorDrawableColor(getBackground(), rippleColor, true);
            } else {
                setBackground(Theme.createSelectorDrawable(rippleColor, Theme.RIPPLE_MASK_CIRCLE_20DP));
            }
        }
    }

    private void checkUi_IconViewVisibility() {
        final float visibility = 1f - animatorLoadingVisibility.getFloatValue();
        final float alpha = lerp(visibility / 2f, visibility, animatorIsEnabled.getFloatValue());

        if (imageView != null) {
            imageView.setAlpha(alpha);
            imageView.setScaleX(lerp(0.4f, 1f, visibility));
            imageView.setScaleY(lerp(0.4f, 1f, visibility) * buttonScaleY);
            imageView.setVisibility(visibility > 0 ? VISIBLE : GONE);
        }
    }

    private void checkUi_LoadingViewVisibility() {
        final float visibility = animatorLoadingVisibility.getFloatValue();
        final float alpha = lerp(visibility / 2f, visibility, animatorIsEnabled.getFloatValue());

        if (loadingIndicatorView != null) {
            loadingIndicatorView.setAlpha(alpha);
            loadingIndicatorView.setScaleX(lerp(0.4f, 1f, visibility));
            loadingIndicatorView.setScaleY(lerp(0.4f, 1f, visibility));

            final int newVisibility = visibility > 0 ? VISIBLE : GONE;
            if (loadingIndicatorView.getVisibility() != newVisibility) {
                loadingIndicatorView.setVisibility(newVisibility);
                loadingIndicatorDrawable.reset();
            }
        }
    }
}
