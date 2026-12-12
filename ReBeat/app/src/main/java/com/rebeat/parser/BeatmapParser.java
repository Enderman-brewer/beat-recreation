package com.rebeat.parser;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

/**
 * Parses Beat Saber beatmap format (v3/v4 JSON).
 * Reads from Info.dat referenced beatmap files.
 */
public class BeatmapParser {

    /** Parse a beatmap JSON file and return list of note data */
    public static List<NoteData> parse(String beatmapJson) {
        List<NoteData> notes = new ArrayList<>();
        
        try {
            JSONObject root = new JSONObject(beatmapJson);
            
            // Check format version
            if (root.has("version")) {
                String version = root.getString("version");
                // v3 or v4 format handling
                if (version.startsWith("4.")) {
                    parseV4Format(root, notes);
                } else {
                    parseV3Format(root, notes);
                }
            } else {
                // Legacy/no version format - try v3
                parseV3Format(root, notes);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return notes;
    }
    
    /** Parse v4 format beatmap */
    private static void parseV4Format(JSONObject root, List<NoteData> notes) {
        // v4 uses collections: colorNotes, bombNotes, obstacleNotes
        // plus itemsData for metadata
        if (root.has("colorNotes")) {
            JSONArray colorNotes = root.getJSONArray("colorNotes");
            for (int i = 0; i < colorNotes.length(); i++) {
                JSONObject note = colorNotes.getJSONObject(i);
                NoteData nd = parseNoteFromV4(note);
                if (nd != null) notes.add(nd);
            }
        }
        
        // Also parse bombs if present
        if (root.has("bombNotes")) {
            JSONArray bombs = root.getJSONArray("bombNotes");
            for (int i = 0; i < bombs.length(); i++) {
                JSONObject bomb = bombs.getJSONObject(i);
                NoteData nd = parseBombFromV4(bomb);
                if (nd != null) notes.add(nd);
            }
        }
        
        // Parse obstacles
        if (root.has("obstacles")) {
            JSONArray obstacles = root.getJSONArray("obstacles");
            for (int i = 0; i < obstacles.length(); i++) {
                JSONObject obs = obstacles.getJSONObject(i);
                NoteData nd = parseObstacleFromV4(obs);
                if (nd != null) notes.add(nd);
            }
        }
    }
    
    /** Parse v3 format beatmap */
    private static void parseV3Format(JSONObject root, List<NoteData> notes) {
        // v3 format: items array with note data
        if (root.has("items")) {
            JSONArray items = root.getJSONArray("items");
            for (int i = 0; i < items.length(); i++) {
                JSONObject item = items.getJSONObject(i);
                NoteData nd = parseNoteFromV3(item);
                if (nd != null) notes.add(nd);
            }
        }
    }
    
    /** Parse a single note from v3 format item */
    private static NoteData parseNoteFromV3(JSONObject item) {
        NoteData nd = new NoteData();
        
        try {
            // Basic v3 fields
            if (item.has("_time")) nd._time = (float) item.getDouble("_time");
            if (item.has("_lineIndex")) nd._lineIndex = item.getInt("_lineIndex");
            if (item.has("_lineLayer")) nd._lineLayer = item.getInt("_lineLayer");
            if (item.has("_type")) nd._type = item.getInt("_type");
            if (item.has("_cutDirection")) nd._cutDirection = item.getInt("_cutDirection");
            
            // Determine note properties from type
            switch (nd._type) {
                case 1: // Single
                    nd.isCuttable = true;
                    nd.isGhost = false;
                    nd.isLongNote = false;
                    nd.saberType = "Red"; // default
                    break;
                case 2: // Mine
                    nd.isCuttable = true;
                    nd.isGhost = false;
                    nd.isLongNote = false;
                    break;
                case 3: // Hold/LongNote
                    nd.isCuttable = false;
                    nd.isLongNote = true;
                    if (item.has("_startHoldTime")) nd._startHoldTime = (float) item.getDouble("_startHoldTime");
                    if (item.has("_endHoldTime")) nd._endHoldTime = (float) item.getDouble("_endHoldTime");
                    break;
                case 4: // Ghost
                    nd.isCuttable = true;
                    nd.isGhost = true;
                    // Ghost uses same physics as Single
                    nd._type = 1; // physics type
                    break;
                case 5: // Saber
                    nd.isCuttable = false;
                    nd.saberType = "Blue";
                    break;
                case 6: // Environment
                    nd.isCuttable = false;
                    nd.isLongNote = false;
                    break;
                default:
                    nd.isCuttable = true;
                    break;
            }
            
            // Calculate lane position from lineIndex
            // 5 lanes: -2, -1, 0, 1, 2 or 0-4
            if (nd._lineIndex >= 0 && nd._lineIndex <= 4) {
                nd._position = new float[]{
                    (-2 + nd._lineIndex * 1.0f),  // x position
                    0,                              // y (will be set by game)
                    0                               // z (spawn distance)
                };
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return nd;
    }
    
    /** Parse a note from v4 format (simplified) */
    private static NoteData parseNoteFromV4(JSONObject note) {
        NoteData nd = new NoteData();
        try {
            if (note.has("_time")) nd._time = (float) note.getDouble("_time");
            if (note.has("_lineIndex")) nd._lineIndex = note.getInt("_lineIndex");
            if (note.has("_lineLayer")) nd._lineLayer = note.getInt("_lineLayer");
            if (note.has("_type")) nd._type = note.getInt("_type");
            if (note.has("_cutDirection")) nd._cutDirection = note.getInt("_cutDirection");
            
            // Similar type handling as v3
            if (nd._type == 4) { // Ghost
                nd.isGhost = true;
                nd.isCuttable = true;
                nd._type = 1; // use single physics
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        return nd;
    }
    
    private static NoteData parseBombFromV4(JSONObject bomb) {
        NoteData nd = new NoteData();
        nd.isCuttable = false; // bombs are avoided, not cut
        nd._type = 2; // mark as mine-type
        return nd;
    }
    
    private static NoteData parseObstacleFromV4(JSONObject obs) {
        NoteData nd = new NoteData();
        nd.isCuttable = false;
        nd._type = 6; // Environment type
        return nd;
    }
}