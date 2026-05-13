package com.tlbbgmtool.model;

public class UserAccount {
    private long id;
    private String name;
    private String password;
    private String question;
    private String answer;
    private String email;
    private String idCard;
    private int point;
    private boolean locked;

    public UserAccount() {}

    public long getId() { return id; }
    public void setId(long v) { this.id = v; }

    public String getName() { return name; }
    public void setName(String v) { this.name = v; }

    public String getPassword() { return password; }
    public void setPassword(String v) { this.password = v; }

    public String getQuestion() { return question; }
    public void setQuestion(String v) { this.question = v; }

    public String getAnswer() { return answer; }
    public void setAnswer(String v) { this.answer = v; }

    public String getEmail() { return email; }
    public void setEmail(String v) { this.email = v; }

    public String getIdCard() { return idCard; }
    public void setIdCard(String v) { this.idCard = v; }

    public int getPoint() { return point; }
    public void setPoint(int v) { this.point = v; }

    public boolean isLocked() { return locked; }
    public void setLocked(boolean v) { this.locked = v; }
}
