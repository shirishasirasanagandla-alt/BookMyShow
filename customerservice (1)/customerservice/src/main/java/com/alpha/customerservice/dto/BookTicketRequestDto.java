package com.alpha.customerservice.dto;



import java.util.List;

public class BookTicketRequestDto {

    private long cid;
    private long sid;
    private List<String> seatno;

    public long getCid() {
        return cid;
    }

    public void setCid(long cid) {
        this.cid = cid;
    }

    public long getSid() {
        return sid;
    }

    public void setSid(long sid) {
        this.sid = sid;
    }

    public List<String> getSeatno() {
        return seatno;
    }

    public void setSeatno(List<String> seatno) {
        this.seatno = seatno;
    }
}
