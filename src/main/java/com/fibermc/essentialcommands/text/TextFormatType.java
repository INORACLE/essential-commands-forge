package com.fibermc.essentialcommands.text;

import com.fibermc.essentialcommands.EssentialCommands;
import dev.jpcode.eccore.config.Option;
import java.util.function.UnaryOperator;
import net.minecraft.network.chat.Style;

public enum TextFormatType {
   Default(EssentialCommands.BACKING_CONFIG.FORMATTING_DEFAULT),
   Accent(EssentialCommands.BACKING_CONFIG.FORMATTING_ACCENT),
   Error(EssentialCommands.BACKING_CONFIG.FORMATTING_ERROR),
   Empty(new Option("---", Style.EMPTY, value -> Style.EMPTY));

   private final Option<Style> style;

   public Style getStyle() {
      return (Style)this.style.getValue();
   }

   public UnaryOperator<Style> nonOverwritingStyleUpdater() {
      return s -> {
         Style style = this.getStyle();
         boolean shouldApply = s.getColor() == null || s == Default.getStyle() || s == Accent.getStyle() || s == Error.getStyle() || s == Empty.getStyle();
         return shouldApply ? s.withColor(style.getColor()) : s;
      };
   }

   private TextFormatType(Option<Style> style) {
      this.style = style;
   }
}
