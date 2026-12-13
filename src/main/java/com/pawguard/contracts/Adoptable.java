package com.pawguard.contracts;

import com.pawguard.model.person.Adopter;

/** Kontrak kelayakan adopsi. Dipenuhi oleh setiap subkelas Animal. (Gabriel: desain; tiap pemilik subkelas: implementasi) */
public interface Adoptable {
    boolean checkEligibility(Adopter adopter);

    /** @return skor 0-100 */
    int calculateMatchScore(Adopter adopter);
}
