package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class VisionMethods {
    Limelight3A limelight;
    LLResult llResult;
    private Telemetry telemetry;
    private enum DetectionTypes{
        POLLEN,
        NECTAR,
        APRILTAGS
    }
    DetectionTypes llDetectionType = DetectionTypes.APRILTAGS;

    public VisionMethods(HardwareMap hardwareMap, Telemetry telemetry){
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.start();
        this.telemetry = telemetry;
    }

    public void switchDetection(){
        ////We will add things in here when we get to it; Like if we press a button(or we can automate it) then it will switch
    }

    public LLResult findLLResult(){
        if (llDetectionType == DetectionTypes.APRILTAGS){
            limelight.pipelineSwitch(0);
        }
        else if (llDetectionType == DetectionTypes.POLLEN){
            limelight.pipelineSwitch(2);
        }
        else if (llDetectionType == DetectionTypes.NECTAR){
            limelight.pipelineSwitch(3);
        }
        return limelight.getLatestResult();
    }

    public Boolean pollenFound(){
        if (findLLResult() != null && findLLResult().isValid() ) {
            return true;
        }
        else{
            return false;
        }
    }

    public void getTx(){
        double tx = findLLResult().getTx();
        telemetry.addData("Tx: ", tx);
    }

    public void getTy(){
        double ty = findLLResult().getTy();
        telemetry.addData("Ty: ", ty);
    }






}
