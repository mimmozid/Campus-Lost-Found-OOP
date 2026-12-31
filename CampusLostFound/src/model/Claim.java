package model;

import java.io.Serializable;

/** Link class between Student and Item. */
public class Claim implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int claimId;
    private int itemId;
    private String studentId;
    private Date claimDate;
    private String proof;
    private ClaimStatus status;

    public Claim(int claimId, int itemId, String studentId, Date claimDate,
                 String proof, ClaimStatus status) {
        this.claimId = claimId;
        this.itemId = itemId;
        this.studentId = studentId;
        this.claimDate = claimDate;
        this.proof = proof;
        this.status = status;
    }

    public int getClaimId() { return claimId; }
    public int getItemId() { return itemId; }
    public String getStudentId() { return studentId; }
    public Date getClaimDate() { return claimDate; }
    public String getProof() { return proof; }
    public ClaimStatus getStatus() { return status; }

    public void setStatus(ClaimStatus status) { this.status = status; }
}
