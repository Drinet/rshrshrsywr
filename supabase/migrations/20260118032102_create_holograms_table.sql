/*
  # Create holograms table

  1. New Tables
    - `holograms`
      - `id` (uuid, primary key) - Unique identifier for each hologram
      - `world` (text) - World/dimension where hologram exists
      - `x` (double precision) - X coordinate
      - `y` (double precision) - Y coordinate
      - `z` (double precision) - Z coordinate
      - `text` (text) - The hologram text with color codes
      - `created_by` (text) - Player who created the hologram
      - `created_at` (timestamptz) - Creation timestamp
      
  2. Security
    - Enable RLS on `holograms` table
    - Add policy for reading hologram data (public read for game server)
    - Add policy for inserting hologram data
    - Add policy for deleting hologram data
*/

CREATE TABLE IF NOT EXISTS holograms (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  world text NOT NULL DEFAULT '',
  x double precision NOT NULL,
  y double precision NOT NULL,
  z double precision NOT NULL,
  text text NOT NULL,
  created_by text NOT NULL DEFAULT '',
  created_at timestamptz DEFAULT now()
);

ALTER TABLE holograms ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Allow read access to holograms"
  ON holograms
  FOR SELECT
  USING (true);

CREATE POLICY "Allow insert access to holograms"
  ON holograms
  FOR INSERT
  WITH CHECK (true);

CREATE POLICY "Allow delete access to holograms"
  ON holograms
  FOR DELETE
  USING (true);

CREATE POLICY "Allow update access to holograms"
  ON holograms
  FOR UPDATE
  USING (true)
  WITH CHECK (true);