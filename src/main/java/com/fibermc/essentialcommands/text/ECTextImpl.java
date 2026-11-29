package com.fibermc.essentialcommands.text;

import com.fibermc.essentialcommands.types.IStyleProvider;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.StringDecomposer;
import org.jetbrains.annotations.Nullable;

public class ECTextImpl extends ECText {
    private static final Pattern PLACEHOLDER =
        Pattern.compile("\\$\\{([^}]*)\\}|%\\d+\\$s|%s");

    private static final String NESTED_PREFIX = "l:";

    private final Object parserContext;

    public ECTextImpl(Map<String, String> stringMap, Object parserContext) {
        super(stringMap);
        this.parserContext = parserContext;
    }

    public static ECText forServer(Map<String, String> stringMap, MinecraftServer server) {
        return new ECTextImpl(stringMap, server);
    }

    @Override
    public String getString(String key) {
        return super.stringMap.getOrDefault(key, key);
    }

    public MutableComponent getTextLiteral(String key, TextFormatType textFormatType) {
        return this.getTextLiteral(key, textFormatType, null);
    }

    public MutableComponent getTextLiteral(String key, TextFormatType textFormatType,
                                           @Nullable IStyleProvider styleProvider) {
        return Component.literal(this.getString(key))
            .setStyle(styleProvider == null ? textFormatType.getStyle() : styleProvider.getStyle(textFormatType));
    }

    @Override
    public MutableComponent getText(String key, Component... args) {
        return this.getTextInternal(key, TextFormatType.Default, null, args);
    }

    @Override
    public MutableComponent getText(String key, TextFormatType textFormatType, Component... args) {
        return this.getTextInternal(key, textFormatType, null, args);
    }

    @Override
    public MutableComponent getText(String key, TextFormatType textFormatType, IStyleProvider styleProvider,
                                    Component... args) {
        return this.getTextInternal(key, textFormatType, styleProvider, args);
    }

    public MutableComponent getTextInternal(String key, TextFormatType textFormatType,
                                            @Nullable IStyleProvider styleProvider, Component... args) {
        return this.format(this.getString(key), textFormatType, styleProvider, args);
    }

    /**
     * Substitutes placeholders in the template. Arguments keep their own styling; the
     * surrounding text takes the format's style.
     */
    protected MutableComponent format(String template, TextFormatType textFormatType,
                                      @Nullable IStyleProvider styleProvider, Component... args) {
        Style specifiedStyle = styleProvider == null
            ? textFormatType.getStyle()
            : styleProvider.getStyle(textFormatType);
        MutableComponent result = Component.empty();

        Matcher matcher = PLACEHOLDER.matcher(template);
        int positional = 0;
        int last = 0;
        while (matcher.find()) {
            if (matcher.start() > last) {
                result.append(Component.literal(template.substring(last, matcher.start())).setStyle(specifiedStyle));
            }
            boolean positionalToken = matcher.group(1) == null && matcher.group().length() == 2;
            result.append(this.resolve(matcher, textFormatType, styleProvider, args, positional));
            if (positionalToken) {
                positional++;
            }
            last = matcher.end();
        }
        if (last < template.length()) {
            result.append(Component.literal(template.substring(last)).setStyle(specifiedStyle));
        }
        return result;
    }

    private Component resolve(Matcher matcher, TextFormatType textFormatType,
                              @Nullable IStyleProvider styleProvider, Component[] args, int positional) {
        String token = matcher.group(1);
        if (token != null) {
            if (token.startsWith(NESTED_PREFIX)) {
                return this.getTextInternal(token.substring(NESTED_PREFIX.length()), textFormatType, styleProvider);
            }
            try {
                return args[Integer.parseInt(token.split(":", 2)[0].trim())];
            } catch (RuntimeException e) {
                return Component.literal(matcher.group());
            }
        }
        String whole = matcher.group();
        if (whole.length() > 2) {
            try {
                int idx = Integer.parseInt(whole.substring(1, whole.length() - 2));
                return idx >= 1 && idx - 1 < args.length ? args[idx - 1] : Component.literal(whole);
            } catch (RuntimeException e) {
                return Component.literal(whole);
            }
        }
        return positional < args.length ? args[positional] : Component.literal(whole);
    }

    @Override
    public boolean hasTranslation(String key) {
        return super.stringMap.containsKey(key);
    }

    @Override
    public boolean isRightToLeft() {
        return false;
    }

    @Override
    public FormattedCharSequence reorder(FormattedText text) {
        return visitor -> text.visit(
            (style, string) -> StringDecomposer.iterateFormatted(string, style, visitor)
                ? java.util.Optional.empty()
                : FormattedText.STOP_ITERATION,
            Style.EMPTY
        ).isPresent();
    }
}
