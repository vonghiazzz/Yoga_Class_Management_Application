package com.example.a1786_coursework.model;
public class Customer extends User {
    private float point;
    private MemberLevel member;
    public enum MemberLevel {
        BRONZE(0),
        SILVER(500),
        GOLD(1000),
        PLATINUM(1500),
        DIAMOND(2000),
        VIP(3000);
        private final float minimumPoints;
        MemberLevel(float minimumPoints) {
            this.minimumPoints = minimumPoints;
        }
        public float getMinimumPoints() {
            return minimumPoints;
        }
        public static MemberLevel getLevelByPoints(float points) {
            if (points < 0) {
                points = 0;
            }
            MemberLevel currentLevel = BRONZE;
            for (MemberLevel level : values()) {
                if (points >= level.getMinimumPoints()) {
                    currentLevel = level;
                } else {
                    break;
                }
            }
            return currentLevel;
        }
    }
    public float getPoint() {
        return point;
    }
    public void setPoint(float point) {
        this.point = point;
    }
    public MemberLevel getMember() {
        return member;
    }
    public void setMember(MemberLevel member) {
        this.member = member;
    }

    public Customer(String ID, String userName, String fullName, String birthday, String address,
                    String email, String pass, String phoneNumber, float point) {
        super(ID, userName, fullName, birthday, address, pass, email, phoneNumber);
        this.point = point;
        this.member = MemberLevel.getLevelByPoints(point);
    }
    public Customer(User user, float point) {
        super(user.getID(), user.getUserName(), user.getFullName(), user.getBirthday(), user.getAddress(), user.getPass(), user.getEmail(), user.getPhoneNumber());
        this.point = point;
        this.member = MemberLevel.getLevelByPoints(point);
    }
    public Customer(){}
}