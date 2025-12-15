package space.plague.chattimestamps.mixin;

import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.client.util.ChatMessages;
import net.minecraft.client.util.TextCollector;
import net.minecraft.text.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import space.plague.chattimestamps.Main;

@Mixin(ChatMessages.class)
public abstract class MixinChatHud {

    @ModifyVariable(method = "breakRenderedChatMessageLines", at = @At("HEAD"), argsOnly = true)
    private static StringVisitable wrapAddMessage(
            StringVisitable message
    ) {
        //if mod is disabled, don't change anything
        if (!Main.getConfig().isEnableMod()) {
            return message;
        }

        TextCollector tc = new TextCollector();

        String formattedTimestamp = Main.getFormattedTimestamp();
        String hoverTextValue = Main.getHoverText().replace('&', '§');

        if (!hoverTextValue.isBlank()) {
            Text hoverText = Text.literal(hoverTextValue)
                    .setStyle(Style.EMPTY.withHoverEvent(
                            new HoverEvent.ShowText(Text.literal(formattedTimestamp.trim()))
                    ));

            tc.add(hoverText);
        } else {
            //get formatted timestamp and add 'reset formatting modifier' to the end of timestamp
            tc.add(StringVisitable.plain(formattedTimestamp + "§r"));
        }

        //add the rest of the message to the timestamp
        tc.add(message);

        //set argument to stamped text
        return tc.getCombined();

    }

}