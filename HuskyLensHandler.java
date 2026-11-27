package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.dfrobot.HuskyLens;
import org.firstinspires.ftc.robotcore.external.Telemetry;

public class HuskyLensHandler {
    private HuskyLens huskylens;
    private HuskyLens.Block[] lastTags = new HuskyLens.Block[0];
    private boolean isDetected = false;
    // Constructor to initialize the hardware
    public HuskyLensHandler(HuskyLens huskylensInstance) {
        this.huskylens = huskylensInstance;
        
        
        if (huskylens.knock()) {
            huskylens.selectAlgorithm(HuskyLens.Algorithm.TAG_RECOGNITION);
        }
    
}
    // Update method to call every loop
    public void update() {
        lastTags = huskylens.blocks();
        isDetected = lastTags.length > 0;
        }
        
    
    public boolean isTagDetected() {
        return isDetected;
    }
    public HuskyLens.Block[] getTags() {
        return lastTags;
    }
}
