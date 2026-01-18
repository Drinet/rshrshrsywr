package com.example.exampleplugin;

import java.util.UUID;

public class Hologram {
    private final UUID id;
    private final String world;
    private final double x;
    private final double y;
    private final double z;
    private final String text;
    private final String createdBy;

    public Hologram(UUID id, String world, double x, double y, double z, String text, String createdBy) {
        this.id = id;
        this.world = world;
        this.x = x;
        this.y = y;
        this.z = z;
        this.text = text;
        this.createdBy = createdBy;
    }

    public Hologram(String world, double x, double y, double z, String text, String createdBy) {
        this(UUID.randomUUID(), world, x, y, z, text, createdBy);
    }

    public UUID getId() {
        return id;
    }

    public String getWorld() {
        return world;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getZ() {
        return z;
    }

    public String getText() {
        return text;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public String[] getLines() {
        return ColorCodeParser.parseLines(text);
    }

    public String getParsedText() {
        return ColorCodeParser.parseColorCodes(text);
    }
}
