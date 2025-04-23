package com.soin.sgrm.model.pos;

import java.util.ArrayList;
import java.util.List;

public class PTreeNode {
    private String release;
    private int id;
    private String status;
    private List<PTreeNode> dependencias;

    public PTreeNode(String release, int id, String status) {
        this.release = release;
        this.id = id;
        this.status = status;
        this.dependencias = new ArrayList<>();
    }

    public void addDependency(PTreeNode dependency) {
        this.dependencias.add(dependency);
    }

    
    public String getRelease() { return release; }
    public void setRelease(String release) { this.release = release; }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public List<PTreeNode> getDependencias() { return dependencias; }
    public void setDependencias(List<PTreeNode> dependencias) { this.dependencias = dependencias; }
}
