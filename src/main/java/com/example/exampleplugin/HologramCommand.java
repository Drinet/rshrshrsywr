package com.example.exampleplugin;

import com.hypixel.hytale.protocol.GameMode;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.CommandBase;
import com.hypixel.hytale.server.world.entity.Entity;
import com.hypixel.hytale.server.world.locations.BlockPosition;
import com.hypixel.hytale.server.world.locations.Location;

import javax.annotation.Nonnull;
import java.util.List;
import java.util.UUID;

public class HologramCommand extends CommandBase {
    private final HologramManager hologramManager;

    public HologramCommand(HologramManager hologramManager) {
        super("hologram", "Manage holograms with color codes. Usage: /hologram <create|remove|list|nearby> [args]");
        this.setPermissionGroup(GameMode.Adventure);
        this.hologramManager = hologramManager;
    }

    @Override
    protected void executeSync(@Nonnull CommandContext ctx) {
        String[] args = ctx.getArgs();

        if (args.length == 0) {
            ctx.sendMessage(Message.raw("§cUsage: /hologram <create|remove|list|nearby>"));
            ctx.sendMessage(Message.raw("§e/hologram create <text> §7- Create a hologram at your location"));
            ctx.sendMessage(Message.raw("§e/hologram remove <radius> §7- Remove holograms within radius"));
            ctx.sendMessage(Message.raw("§e/hologram list §7- List all holograms"));
            ctx.sendMessage(Message.raw("§e/hologram nearby <radius> §7- List nearby holograms"));
            ctx.sendMessage(Message.raw("§7Use §e& §7for color codes (e.g., &a for green)"));
            ctx.sendMessage(Message.raw("§7Use §e\\n §7or §e| §7for new lines"));
            return;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "create":
                handleCreate(ctx, args);
                break;
            case "remove":
                handleRemove(ctx, args);
                break;
            case "list":
                handleList(ctx);
                break;
            case "nearby":
                handleNearby(ctx, args);
                break;
            default:
                ctx.sendMessage(Message.raw("§cUnknown subcommand: " + subCommand));
                break;
        }
    }

    private void handleCreate(CommandContext ctx, String[] args) {
        if (args.length < 2) {
            ctx.sendMessage(Message.raw("§cUsage: /hologram create <text>"));
            ctx.sendMessage(Message.raw("§7Example: /hologram create &aHello &bWorld!"));
            ctx.sendMessage(Message.raw("§7Use \\n or | for multiple lines"));
            return;
        }

        StringBuilder textBuilder = new StringBuilder();
        for (int i = 1; i < args.length; i++) {
            if (i > 1) textBuilder.append(" ");
            textBuilder.append(args[i]);
        }
        String text = textBuilder.toString();

        Entity executor = ctx.getExecutor();
        if (executor == null) {
            ctx.sendMessage(Message.raw("§cThis command must be executed by a player!"));
            return;
        }

        Location location = executor.getLocation();
        String world = location.getWorld().getName();
        double x = location.getX();
        double y = location.getY() + 2.0;
        double z = location.getZ();
        String creator = executor.getName();

        hologramManager.createHologram(world, x, y, z, text, creator).thenAccept(hologram -> {
            ctx.sendMessage(Message.raw("§aHologram created! ID: §e" + hologram.getId()));
            ctx.sendMessage(Message.raw("§7Location: §f" + String.format("%.1f, %.1f, %.1f", x, y, z)));

            String[] lines = hologram.getLines();
            ctx.sendMessage(Message.raw("§7Preview:"));
            for (String line : lines) {
                String parsed = ColorCodeParser.parseColorCodes(line);
                ctx.sendMessage(Message.raw(parsed));
            }
        }).exceptionally(ex -> {
            ctx.sendMessage(Message.raw("§cFailed to create hologram: " + ex.getMessage()));
            return null;
        });
    }

    private void handleRemove(CommandContext ctx, String[] args) {
        if (args.length < 2) {
            ctx.sendMessage(Message.raw("§cUsage: /hologram remove <radius>"));
            ctx.sendMessage(Message.raw("§7Removes all holograms within the specified radius"));
            return;
        }

        double radius;
        try {
            radius = Double.parseDouble(args[1]);
        } catch (NumberFormatException e) {
            ctx.sendMessage(Message.raw("§cInvalid radius! Must be a number."));
            return;
        }

        Entity executor = ctx.getExecutor();
        if (executor == null) {
            ctx.sendMessage(Message.raw("§cThis command must be executed by a player!"));
            return;
        }

        Location location = executor.getLocation();
        String world = location.getWorld().getName();
        double x = location.getX();
        double y = location.getY();
        double z = location.getZ();

        List<Hologram> nearby = hologramManager.getNearbyHolograms(world, x, y, z, radius);

        if (nearby.isEmpty()) {
            ctx.sendMessage(Message.raw("§cNo holograms found within " + radius + " blocks."));
            return;
        }

        int removed = 0;
        for (Hologram hologram : nearby) {
            hologramManager.removeHologram(hologram.getId()).thenAccept(success -> {
                if (!success) {
                    ctx.sendMessage(Message.raw("§cFailed to remove hologram: " + hologram.getId()));
                }
            });
            removed++;
        }

        ctx.sendMessage(Message.raw("§aRemoved " + removed + " hologram(s) within " + radius + " blocks."));
    }

    private void handleList(CommandContext ctx) {
        var holograms = hologramManager.getAllHolograms();

        if (holograms.isEmpty()) {
            ctx.sendMessage(Message.raw("§cNo holograms exist."));
            return;
        }

        ctx.sendMessage(Message.raw("§e=== Holograms (" + holograms.size() + ") ==="));
        for (Hologram hologram : holograms) {
            String location = String.format("%.1f, %.1f, %.1f", hologram.getX(), hologram.getY(), hologram.getZ());
            String preview = hologram.getText();
            if (preview.length() > 30) {
                preview = preview.substring(0, 27) + "...";
            }

            ctx.sendMessage(Message.raw("§7ID: §f" + hologram.getId()));
            ctx.sendMessage(Message.raw("§7Location: §f" + location + " §7in §f" + hologram.getWorld()));
            ctx.sendMessage(Message.raw("§7Text: §f" + preview));
            ctx.sendMessage(Message.raw("§7Creator: §f" + hologram.getCreatedBy()));
            ctx.sendMessage(Message.raw(""));
        }
    }

    private void handleNearby(CommandContext ctx, String[] args) {
        double radius = 10.0;
        if (args.length >= 2) {
            try {
                radius = Double.parseDouble(args[1]);
            } catch (NumberFormatException e) {
                ctx.sendMessage(Message.raw("§cInvalid radius! Using default: 10 blocks"));
            }
        }

        Entity executor = ctx.getExecutor();
        if (executor == null) {
            ctx.sendMessage(Message.raw("§cThis command must be executed by a player!"));
            return;
        }

        Location location = executor.getLocation();
        String world = location.getWorld().getName();
        double x = location.getX();
        double y = location.getY();
        double z = location.getZ();

        List<Hologram> nearby = hologramManager.getNearbyHolograms(world, x, y, z, radius);

        if (nearby.isEmpty()) {
            ctx.sendMessage(Message.raw("§cNo holograms found within " + radius + " blocks."));
            return;
        }

        ctx.sendMessage(Message.raw("§e=== Nearby Holograms (" + nearby.size() + ") ==="));
        for (Hologram hologram : nearby) {
            double dx = hologram.getX() - x;
            double dy = hologram.getY() - y;
            double dz = hologram.getZ() - z;
            double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);

            String preview = hologram.getText();
            if (preview.length() > 30) {
                preview = preview.substring(0, 27) + "...";
            }

            ctx.sendMessage(Message.raw("§7Distance: §f" + String.format("%.1f", distance) + "m"));
            ctx.sendMessage(Message.raw("§7ID: §f" + hologram.getId()));
            ctx.sendMessage(Message.raw("§7Text: §f" + preview));
            ctx.sendMessage(Message.raw(""));
        }
    }
}
