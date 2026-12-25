package com.ntnewhorizons.primordium;

import java.util.List;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChatComponentTranslation;

import com.ntnewhorizons.primordium.heat.ItemHeat;

public class PrimCommand extends CommandBase {

    @Override
    public String getCommandName() {
        return "primordium";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/primordium heat <C>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (args.length == 0) throw new WrongUsageException(getCommandUsage(sender));
        if (!sender.canCommandSenderUseCommand(2, getCommandName())) {
            sender.addChatMessage(new ChatComponentTranslation("commands.generic.permission"));
            return;
        }
        EntityPlayerMP player = getCommandSenderAsPlayer(sender);
        if (args.length < 2) throw new WrongUsageException(getCommandUsage(sender));
        if (args[0].equals("heat") && player.getHeldItem() != null)
            ItemHeat.set(player.getHeldItem(), parseIntBounded(sender, args[1], 0, 2000));
        else throw new WrongUsageException(getCommandUsage(sender));
    }

    @Override
    public List addTabCompletionOptions(ICommandSender sender, String[] args) {
        return args.length == 1 ? getListOfStringsMatchingLastWord(args, "heat") : null;
    }
}
