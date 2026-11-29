package com.fibermc.essentialcommands.text;

import com.fibermc.essentialcommands.EssentialCommands;
import com.fibermc.essentialcommands.access.ServerPlayerEntityAccess;
import com.fibermc.essentialcommands.playerdata.PlayerProfile;
import com.fibermc.essentialcommands.types.IStyleProvider;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.GsonHelper;
import org.jetbrains.annotations.Nullable;

public abstract class ECText {
   protected final Map<String, String> stringMap;
   private static final Gson GSON = new Gson();
   private static final Pattern TOKEN_PATTERN = Pattern.compile("%(\\d+\\$)?[\\d.]*[df]");
   public static final String DEFAULT_LANGUAGE_SPEC = "zh_cn";
   private static volatile ECText instance = create(EssentialCommands.CONFIG.LANGUAGE);
   private static MinecraftServer server;

   protected ECText(Map<String, String> stringMap) {
      this.stringMap = stringMap;
   }

   public static void init(MinecraftServer server) {
      ECText.server = server;
   }

   private static ECText create(String langId) {
      Builder<String, String> builder = ImmutableMap.builder();
      String resourceFString = "/assets/essential_commands/lang/%s.json";
      String resourceLocation = String.format("/assets/essential_commands/lang/%s.json", langId);

      try {
         InputStream inputStream = ECText.class.getResourceAsStream(resourceLocation);
         if (inputStream == null) {
            EssentialCommands.LOGGER.info(String.format("No EC lang file for the language '%s' found. Defaulting to 'zh_cn'.", langId));
            inputStream = ECText.class.getResourceAsStream(String.format("/assets/essential_commands/lang/%s.json", DEFAULT_LANGUAGE_SPEC));
         }

         try {
            load(inputStream, builder::put);
         } catch (Throwable var8) {
            if (inputStream != null) {
               try {
                  inputStream.close();
               } catch (Throwable var7) {
                  var8.addSuppressed(var7);
               }
            }

            throw var8;
         }

         if (inputStream != null) {
            inputStream.close();
         }
      } catch (IOException | JsonParseException var9) {
         EssentialCommands.LOGGER.error("Couldn't read strings from {}", resourceLocation, var9);
      }

      Map<String, String> map = builder.build();
      return instance = (ECText)(server == null ? new ECTextImpl(map, (Object) null) : ECTextImpl.forServer(map, server));
   }

   public static void load(InputStream inputStream, BiConsumer<String, String> entryConsumer) {
      JsonObject jsonObject = (JsonObject)GSON.fromJson(new InputStreamReader(inputStream, StandardCharsets.UTF_8), JsonObject.class);

      for (Entry<String, JsonElement> stringJsonElementEntry : jsonObject.entrySet()) {
         String key = stringJsonElementEntry.getKey();
         JsonElement value = stringJsonElementEntry.getValue();
         String string = TOKEN_PATTERN.matcher(GsonHelper.convertToString(value, key)).replaceAll("%$1s");
         entryConsumer.accept(key, string);
      }
   }

   public static ECText getInstance() {
      return instance;
   }

   public abstract String getString(String var1);

   public abstract MutableComponent getText(String var1, Component... var2);

   public abstract MutableComponent getText(String var1, TextFormatType var2, Component... var3);

   public abstract MutableComponent getText(String var1, TextFormatType var2, IStyleProvider var3, Component... var4);

   public abstract boolean hasTranslation(String var1);

   public abstract boolean isRightToLeft();

   public abstract FormattedCharSequence reorder(FormattedText var1);

   public MutableComponent literal(String str) {
      return Component.literal(str).setStyle(EssentialCommands.CONFIG.FORMATTING_DEFAULT);
   }

   public MutableComponent accent(String str) {
      return Component.literal(str).setStyle(EssentialCommands.CONFIG.FORMATTING_ACCENT);
   }

   public MutableComponent error(String str) {
      return Component.literal(str).setStyle(EssentialCommands.CONFIG.FORMATTING_ERROR);
   }

   public List<FormattedCharSequence> reorder(List<FormattedText> texts) {
      return texts.stream().map(this::reorder).collect(ImmutableList.toImmutableList());
   }

   public static ECText forPlayer(ServerPlayer player) {
      return new PlayerECTextImpl(
         getInstance().stringMap, player, PlayerProfile.access(player)
      );
   }

   public static ECText access(@Nullable ServerPlayer player) {
      return player == null ? getInstance() : ((ServerPlayerEntityAccess)player).ec$getEcText();
   }

   static {
      EssentialCommands.BACKING_CONFIG.LANGUAGE.changeEvent.register((Consumer<String>)langId -> instance = create(langId));
   }
}
