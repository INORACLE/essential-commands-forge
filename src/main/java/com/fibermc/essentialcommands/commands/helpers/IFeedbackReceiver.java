package com.fibermc.essentialcommands.commands.helpers;

import net.minecraft.network.chat.Component;

public interface IFeedbackReceiver {
   void sendCommandFeedback(Component var1);

   void sendCommandFeedback(String var1, Component... var2);

   void sendCommandError(Component var1);

   void sendCommandError(String var1, Component... var2);
}
