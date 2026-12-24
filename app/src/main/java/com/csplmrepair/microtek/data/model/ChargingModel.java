package com.csplmrepair.microtek.data.model;

public class ChargingModel {
    private InitialReadingDetails initial_btr;
    private FinalReadingDetails final_btr;

    public ChargingModel(InitialReadingDetails initial_btr, FinalReadingDetails final_btr) {
        this.initial_btr = initial_btr;
        this.final_btr = final_btr;
    }
    public InitialReadingDetails getInitial_btr() {
        return initial_btr;
    }

    public void setInitial_btr(InitialReadingDetails initial_btr) {
        this.initial_btr = initial_btr;
    }

    public FinalReadingDetails getFinal_btr() {
        return final_btr;
    }

    public void setFinal_btr(FinalReadingDetails final_btr) {
        this.final_btr = final_btr;
    }
}
