package com.otel.backend.model;

public class Oda {
    private int odaId;
    private String odaNumarasi;
    private String odaTipi;
    private double fiyat;
    private boolean musait;
    public Oda(int odaId,String odaNumarasi,String odaTipi,double fiyat,boolean musait){
        this.odaId=odaId;
        this.odaNumarasi=odaNumarasi;
        this.odaTipi=odaTipi;
        this.fiyat=fiyat;
        this.musait=musait;
    }
    public int getOdaId(){
        return odaId;
    }   
    public String getOdaNumarasi(){
        return odaNumarasi;
    }
    public String getOdaTipi(){
        return odaTipi;
    }
    public double getFiyat(){
        return fiyat;
    }
    public boolean isMusait(){
        return musait;
    }
}
