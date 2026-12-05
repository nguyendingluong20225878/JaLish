package app.jalish.application;

import java.util.UUID;

public interface AuthService {
    void register(String email,String password,String ip);
    void resend(String email,String ip);
    void verify(String token);
    Session login(String email,String password,String ip);
    RefreshResult refresh(String token);
    void logout(String token);
    boolean active(UUID user);
    void requireActive(UUID user);
    void requireRole(UUID user,String role);
    void requireLearningProfile(UUID user,String knownLanguage,String targetLanguage);
    Profile me(UUID user);
    Profile updateMe(UUID user,ProfileUpdate input);
    record Session(String accessToken,String refreshToken) { @Override public String toString() { return "Session[redacted]"; } }
    record RefreshResult(Session session,String error) {}
    record Profile(UUID id,String email,String knownLanguage,String targetLanguage,String englishLevel,String japaneseLevel,
                   String timezone,Integer dailyGoalMinutes,long version) {
        @Override public String toString() { return "Profile[id="+id+",redacted]"; }
    }
    record ProfileUpdate(String knownLanguage,String targetLanguage,String englishLevel,String japaneseLevel,String timezone,int dailyGoalMinutes,long version) {}
}
