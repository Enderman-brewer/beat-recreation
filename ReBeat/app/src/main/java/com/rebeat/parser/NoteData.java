package com.rebeat.parser;

/**
 * Represents a single note/saber/obstacle from a Beat Saber beatmap.
 * Based on the v3/v4 beatmap format specification from BSMG Wiki.
 */
public class NoteData {
    // Spawn beat (timing)
    public float _time;
    
    // Lane index: 0=Leftmost, 4=Rightmost
    public int _lineIndex;
    
    // Lane layer
    public int _lineLayer;
    
    // Note type: 1=Single, 2=Mine, 3=Hold, 4=Ghost, 5=Saber, 6=Environment
    public int _type;
    
    // Cut direction: 0=Up, 1=Down, 2=Left, 3=Right
    public int _cutDirection;
    
    // Whether this note is cuttable (true for Single/Mine, false for Hold/Environment etc.)
    public boolean isCuttable;
    
    // Whether this is a ghost note (rendered translucent)
    public boolean isGhost;
    
    // Whether this is a long/hold note
    public boolean isLongNote;
    
    // Hold start/end times (for long notes)
    public float _startHoldTime;
    public float _endHoldTime;
    
    // Note direction vector (for trajectory calculation)
    public float[] _direction;
    
    // Note position in world space (x, y, z)
    public float[] _position;
    
    // Note length/width
    public float _length;
    
    // Saber type: "Red" or "Blue"
    public String saberType;
    
    public NoteData() {
        _direction = new float[3];
        _position = new float[3];
    }
}