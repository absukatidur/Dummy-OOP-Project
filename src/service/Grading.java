package service;

import model.Attempt;

/** Strategi penilaian sebuah attempt. */
public interface Grading {

    /** @return nilai 0 - 100 */
    double grade(Attempt attempt);
}
