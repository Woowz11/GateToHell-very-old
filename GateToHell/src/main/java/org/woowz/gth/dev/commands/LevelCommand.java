package org.woowz.gth.dev.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import org.woowz.gth.Gth;

import java.util.List;
import java.util.logging.Logger;

public class LevelCommand {
    public LevelCommand(CommandDispatcher<CommandSourceStack> dispatcher){
        dispatcher.register(Commands.literal("gth_level").then(Commands.literal("look").executes((command) -> {
            return 0;
        })));
    }

    private int lookLevels(CommandSourceStack source) throws CommandSyntaxException{
        source.sendSuccess(Component.literal("hi"), true);
        return 1;
    }
}
