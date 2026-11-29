package com.fibermc.essentialcommands.types;

import com.fibermc.essentialcommands.text.TextFormatType;
import java.util.function.UnaryOperator;
import net.minecraft.network.chat.Style;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface IStyleProvider {
   @Nullable
   Style getFormattingDefault();

   @Nullable
   Style getFormattingAccent();

   @Nullable
   Style getFormattingError();

   @NotNull
   default Style getStyle(TextFormatType textFormatType) {
      Style styleOverride = switch (textFormatType) {
         case Default -> this.getFormattingDefault();
         case Accent -> this.getFormattingAccent();
         case Error -> this.getFormattingError();
         case Empty -> null;
      };
      return styleOverride != null ? styleOverride : textFormatType.getStyle();
   }

   default UnaryOperator<Style> nonOverwritingColorUpdater(TextFormatType textFormatType) {
      return s -> {
         boolean shouldApply = s.getColor() == null
            || s == TextFormatType.Default.getStyle()
            || s == TextFormatType.Accent.getStyle()
            || s == TextFormatType.Error.getStyle()
            || s == TextFormatType.Empty.getStyle()
            || s == this.getFormattingDefault()
            || s == this.getFormattingAccent()
            || s == this.getFormattingError();
         return shouldApply ? s.withColor(this.getStyle(textFormatType).getColor()) : s;
      };
   }
}
