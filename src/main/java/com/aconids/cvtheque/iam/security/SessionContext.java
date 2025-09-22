package com.aconids.cvtheque.iam.security;

import com.aconids.cvtheque.iam.dto.UserSessionDto;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SessionContext {
    private final Map<String, UserSessionDto> sessions = new ConcurrentHashMap<>();
    public void register(UserSessionDto s) { if (s != null && s.login()!=null) sessions.put(s.login(), s); }
    public Optional<UserSessionDto> find(String login) { return Optional.ofNullable(sessions.get(login)); }
    public boolean isRegistered(String login) { return sessions.containsKey(login); }
    public void evict(String login) { sessions.remove(login); }
}
