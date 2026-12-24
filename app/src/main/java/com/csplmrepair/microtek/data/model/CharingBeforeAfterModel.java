package com.csplmrepair.microtek.data.model;

import java.util.List;

public class CharingBeforeAfterModel {
    private String job_no;
    private List<ImageDetailModel> imagepathdetails;
    private List<InitialReadingDetails> initialreadingdetails;
    private List<FinalReadingDetails> finalreadingdetails;

    public String getJob_no() {
        return job_no;
    }

    public void setJob_no(String job_no) {
        this.job_no = job_no;
    }

    public List<ImageDetailModel> getImagepathdetails() {
        return imagepathdetails;
    }

    public void setImagepathdetails(List<ImageDetailModel> imagepathdetails) {
        this.imagepathdetails = imagepathdetails;
    }

    public List<InitialReadingDetails> getInitialreadingdetails() {
        return initialreadingdetails;
    }

    public void setInitialreadingdetails(List<InitialReadingDetails> initialreadingdetails) {
        this.initialreadingdetails = initialreadingdetails;
    }

    public List<FinalReadingDetails> getFinalreadingdetails() {
        return finalreadingdetails;
    }

    public void setFinalreadingdetails(List<FinalReadingDetails> finalreadingdetails) {
        this.finalreadingdetails = finalreadingdetails;
    }
}
