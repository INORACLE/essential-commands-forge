package com.fibermc.essentialcommands.util;

import com.fibermc.essentialcommands.ECPerms;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;

public final class NicknameTextUtil {
   private NicknameTextUtil() {
   }

   public static boolean areAllTrue(boolean... array) {
      for (boolean b : array) {
         if (!b) {
            return false;
         }
      }

      return true;
   }

   private static boolean hasPermissionForTextFragment(Component text, NicknameTextUtil.NickPerms sourcePerms) {
      Style style = text.getStyle();
      return areAllTrue(
         sourcePerms.color || style.getColor() == null,
         sourcePerms.fancy
            || !style.isBold() && !style.isItalic() && !style.isObfuscated() && !style.isStrikethrough() && !style.isUnderlined()
            || !style.getFont().equals(new ResourceLocation("minecraft:default")),
         sourcePerms.click || style.getClickEvent() == null,
         sourcePerms.hover || style.getHoverEvent() == null
      );
   }

   public static boolean checkPerms(Component parentText, NicknameTextUtil.NickPerms sourcePerms) {
      if (parentText == null) {
         return true;
      } else {
         boolean hasRequiredPerms = hasPermissionForTextFragment(parentText, sourcePerms);

         for (Component text : parentText.getSiblings()) {
            if (!checkPerms(text, sourcePerms)) {
               hasRequiredPerms = false;
               break;
            }

            if (!hasPermissionForTextFragment(text, sourcePerms)) {
               hasRequiredPerms = false;
               break;
            }
         }

         return hasRequiredPerms;
      }
   }

   public static boolean checkPerms(Component parentText, CommandSourceStack source) {
      return checkPerms(parentText, new NicknameTextUtil.NickPerms(source));
   }

   private static final class NickPerms {
      public final boolean color;
      public final boolean fancy;
      public final boolean hover;
      public final boolean click;

      private NickPerms(CommandSourceStack source) {
         this.color = ECPerms.check(source, "essentialcommands.nickname.style.color");
         this.fancy = ECPerms.check(source, "essentialcommands.nickname.style.fancy");
         this.hover = ECPerms.check(source, "essentialcommands.nickname.style.hover");
         this.click = ECPerms.check(source, "essentialcommands.nickname.style.click");
      }
   }
}
