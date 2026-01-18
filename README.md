# Hytale Hologram Plugin

A Hytale plugin that allows you to create floating text holograms with Minecraft-style color codes and formatting.

## Features

- Create holograms with custom text
- Minecraft-style color codes support (`&a`, `&c`, `&e`, etc.)
- Multi-line support using `\n` or `|`
- Persistent storage using Supabase
- List, search, and remove holograms
- Location-based hologram management

## Commands

- `/hologram create <text>` - Create a hologram at your location
- `/hologram remove <radius>` - Remove holograms within radius
- `/hologram list` - List all holograms
- `/hologram nearby <radius>` - List holograms near you

## Color Codes

Use `&` followed by a character for colors:
- `&0` - Black
- `&1` - Dark Blue
- `&2` - Dark Green
- `&3` - Dark Aqua
- `&4` - Dark Red
- `&5` - Dark Purple
- `&6` - Gold
- `&7` - Gray
- `&8` - Dark Gray
- `&9` - Blue
- `&a` - Green
- `&b` - Aqua
- `&c` - Red
- `&d` - Light Purple
- `&e` - Yellow
- `&f` - White
- `&l` - Bold
- `&m` - Strikethrough
- `&n` - Underline
- `&o` - Italic
- `&r` - Reset

## Examples

```
/hologram create &aHello &bWorld!
/hologram create &lBold Text&r\n&oItalic Line 2
/hologram create &6Gold|&cRed|&9Blue
/hologram nearby 20
/hologram remove 5
```

## Setup

### 1. Configure Supabase (Optional)

If you want persistent hologram storage:

1. Create a Supabase account at https://supabase.com
2. Create a new project
3. Get your project URL and anon key from Settings > API
4. Edit the `.env` file:
   ```
   SUPABASE_URL=your_project_url
   SUPABASE_ANON_KEY=your_anon_key
   ```

The plugin works without Supabase, but holograms won't persist between server restarts.

### 2. Build the Plugin

```bash
./gradlew build
```

### 3. Run the Server

```bash
./gradlew runServer
```

## Installation

1. Build the plugin using `./gradlew build`
2. Find the compiled JAR in `build/libs/`
3. Place it in your Hytale server's plugins folder
4. Restart your server

