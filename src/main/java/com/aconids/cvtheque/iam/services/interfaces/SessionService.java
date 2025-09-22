package com.aconids.cvtheque.iam.services.interfaces;

import com.aconids.cvtheque.iam.dto.UserSessionDto;

public interface SessionService {
    /** Renvoie la session en cache si présente, sinon la construit et la met en cache. */
    UserSessionDto getOrLoad();

    /** Force l’invalidation de la session du user courant. */
    void evictCurrent();
}
