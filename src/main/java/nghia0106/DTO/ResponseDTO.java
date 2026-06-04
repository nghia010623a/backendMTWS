package nghia0106.DTO;

public class ResponseDTO {
    private String ho;
    private String ten;
    private Integer tuoi;
    public ResponseDTO(String ho,String ten,Integer tuoi){
        this.ho=ho;
        this.ten=ten;
        this.tuoi=tuoi;

    }
    public void setHo(String ho) {
        this.ho = ho;
    }

    public void setTen(String ten) {
        this.ten = ten;
    }

    public void setTuoi(Integer tuoi) {
        this.tuoi = tuoi;
    }

    public String getHo() {
        return ho;
    }

    public String getTen() {
        return ten;
    }

    public Integer getTuoi() {
        return tuoi;
    }
    

}
