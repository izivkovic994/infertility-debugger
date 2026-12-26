import type { AssessmentResponse } from '../app/api/contract';
import allNegative from './responses/all-negative.json';
import answersFinding from './responses/answers-finding.json';
import answersInvestigation from './responses/answers-investigation.json';
import answersResult from './responses/answers-result.json';
import galactorrhea from './responses/galactorrhea.json';
import galactorrheaMeasurementUnknown from './responses/galactorrhea-measurement-unknown.json';
import galactorrheaMeasurementNotPerformed from './responses/galactorrhea-measurement-not-performed.json';
import galactorrheaMeasurementPerformed from './responses/galactorrhea-measurement-performed.json';
import galactorrheaMeasurementNotApplicable from './responses/galactorrhea-measurement-not-applicable.json';
import galactorrheaMeasurementContradictory from './responses/galactorrhea-measurement-contradictory.json';
import galactorrheaWithResult from './responses/galactorrhea-with-result.json';
import irregularFshOnly from './responses/irregular-fsh-only.json';
import vignette2AmenorrheaDysmenorrhea from './responses/vignette-2-amenorrhea-dysmenorrhea.json';
import identicalRecords from './responses/identical-records.json';
import maleNotUsed from './responses/male-not-used.json';
import menstrualRegular from './responses/menstrual-regular.json';
import numberWithoutUnit from './responses/number-without-unit.json';
import resultsNormal from './responses/results-normal.json';
import bothPartners from './responses/both-partners.json';
import empty from './responses/empty.json';
import onlyCouple from './responses/only-couple.json';
import onlyMale from './responses/only-male.json';
import painAbsent from './responses/pain-absent.json';
import painConflicting from './responses/pain-conflicting.json';
import prepared1 from './responses/prepared-1.json';
import prepared2 from './responses/prepared-2.json';
import prolactinWithRange from './responses/prolactin-with-range.json';
import statesWithoutFinding from './responses/states-without-finding.json';
import vignette1 from './responses/vignette-1.json';
import vignette1Oligomenorrhea from './responses/vignette-1-oligomenorrhea.json';
import vignette1TestosteroneUnclassified from './responses/vignette-1-testosterone-unclassified.json';
import vignette2 from './responses/vignette-2.json';
import vignette2Amenorrhea from './responses/vignette-2-amenorrhea.json';
import vignette3 from './responses/vignette-3.json';
import vignette4 from './responses/vignette-4.json';
import vignette4ReserveNotApplicable from './responses/vignette-4-reserve-not-applicable.json';
import vignette4ReservePerformed from './responses/vignette-4-reserve-performed.json';
import vignette4SemenApplicable from './responses/vignette-4-semen-applicable.json';
import vignette5 from './responses/vignette-5.json';
import vignette5TubalApplicable from './responses/vignette-5-tubal-applicable.json';
import vignette5TubalResult from './responses/vignette-5-tubal-result.json';
import vignette6 from './responses/vignette-6.json';
import vignette6TubalContradictory from './responses/vignette-6-tubal-contradictory.json';
import vignette6TubalNotApplicable from './responses/vignette-6-tubal-not-applicable.json';
import vignette7 from './responses/vignette-7.json';
import vignette7BothApplicable from './responses/vignette-7-both-applicable.json';
import vignette7SemenContradictory from './responses/vignette-7-semen-contradictory.json';
import vignette7SemenTwoRecords from './responses/vignette-7-semen-two-records.json';
import vignette7UltrasoundApplicabilityContradictory from './responses/vignette-7-ultrasound-applicability-contradictory.json';
import vignette7UltrasoundApplicable from './responses/vignette-7-ultrasound-applicable.json';
import vignette7UltrasoundContradictory from './responses/vignette-7-ultrasound-contradictory.json';
import vignette7UltrasoundNotApplicable from './responses/vignette-7-ultrasound-not-applicable.json';
import vignette7UltrasoundPerformanceUnanswered from './responses/vignette-7-ultrasound-performance-unanswered.json';
import vignette7UltrasoundPerformanceUnknown from './responses/vignette-7-ultrasound-performance-unknown.json';
import vignette7UltrasoundPerformed from './responses/vignette-7-ultrasound-performed.json';
import vignette7UltrasoundUnknown from './responses/vignette-7-ultrasound-unknown.json';
import pcos17AndrogenOvaries from './responses/pcos-17-androgen-ovaries.json';
import pcos17AndrogenOvulatory from './responses/pcos-17-androgen-ovulatory.json';
import pcos18AndrogenOvaries from './responses/pcos-18-androgen-ovaries.json';
import pcosNotMet from './responses/pcos-not-met.json';
import pcosUnknownFeatures from './responses/pcos-unknown-features.json';
import rangeDiffers from './responses/range-differs.json';
import rangeOneLimit from './responses/range-one-limit.json';
import rangeUsed from './responses/range-used.json';
import vignette3TshRaised from './responses/vignette-3-tsh-raised.json';
import vignette5TubalBlocked from './responses/vignette-5-tubal-blocked.json';
import vignette5TubalOpen from './responses/vignette-5-tubal-open.json';
import vignette7SemenOutside from './responses/vignette-7-semen-outside.json';
import fshBesideEstradiol from './responses/fsh-beside-estradiol.json';
import pcosTestosteroneWithinRange from './responses/pcos-testosterone-within-range.json';
import vignette7TubalUnclear from './responses/vignette-7-tubal-unclear.json';
import twoPerformed from './responses/two-performed.json';

/** Real backend responses, by scenario name. */
export const RESPONSES = {
  'all-negative': allNegative,
  'answers-finding': answersFinding,
  'answers-investigation': answersInvestigation,
  'answers-result': answersResult,
  galactorrhea: galactorrhea,
  'galactorrhea-measurement-unknown': galactorrheaMeasurementUnknown,
  'galactorrhea-measurement-not-performed': galactorrheaMeasurementNotPerformed,
  'galactorrhea-measurement-performed': galactorrheaMeasurementPerformed,
  'galactorrhea-measurement-not-applicable': galactorrheaMeasurementNotApplicable,
  'galactorrhea-measurement-contradictory': galactorrheaMeasurementContradictory,
  'galactorrhea-with-result': galactorrheaWithResult,
  'irregular-fsh-only': irregularFshOnly,
  'vignette-2-amenorrhea-dysmenorrhea': vignette2AmenorrheaDysmenorrhea,
  'identical-records': identicalRecords,
  'male-not-used': maleNotUsed,
  'menstrual-regular': menstrualRegular,
  'number-without-unit': numberWithoutUnit,
  'results-normal': resultsNormal,
  'both-partners': bothPartners,
  empty: empty,
  'only-couple': onlyCouple,
  'only-male': onlyMale,
  'pain-absent': painAbsent,
  'pain-conflicting': painConflicting,
  'prepared-1': prepared1,
  'prepared-2': prepared2,
  'prolactin-with-range': prolactinWithRange,
  'states-without-finding': statesWithoutFinding,
  'vignette-1': vignette1,
  'vignette-1-oligomenorrhea': vignette1Oligomenorrhea,
  'vignette-1-testosterone-unclassified': vignette1TestosteroneUnclassified,
  'vignette-2': vignette2,
  'vignette-2-amenorrhea': vignette2Amenorrhea,
  'vignette-3': vignette3,
  'vignette-4': vignette4,
  'vignette-4-reserve-not-applicable': vignette4ReserveNotApplicable,
  'vignette-4-reserve-performed': vignette4ReservePerformed,
  'vignette-4-semen-applicable': vignette4SemenApplicable,
  'vignette-5': vignette5,
  'vignette-5-tubal-applicable': vignette5TubalApplicable,
  'vignette-5-tubal-result': vignette5TubalResult,
  'vignette-6': vignette6,
  'vignette-6-tubal-contradictory': vignette6TubalContradictory,
  'vignette-6-tubal-not-applicable': vignette6TubalNotApplicable,
  'vignette-7': vignette7,
  'vignette-7-both-applicable': vignette7BothApplicable,
  'vignette-7-semen-contradictory': vignette7SemenContradictory,
  'vignette-7-semen-two-records': vignette7SemenTwoRecords,
  'vignette-7-ultrasound-applicability-contradictory':
    vignette7UltrasoundApplicabilityContradictory,
  'vignette-7-ultrasound-applicable': vignette7UltrasoundApplicable,
  'vignette-7-ultrasound-contradictory': vignette7UltrasoundContradictory,
  'vignette-7-ultrasound-not-applicable': vignette7UltrasoundNotApplicable,
  'vignette-7-ultrasound-performance-unanswered': vignette7UltrasoundPerformanceUnanswered,
  'vignette-7-ultrasound-performance-unknown': vignette7UltrasoundPerformanceUnknown,
  'vignette-7-ultrasound-performed': vignette7UltrasoundPerformed,
  'vignette-7-ultrasound-unknown': vignette7UltrasoundUnknown,
  'pcos-17-androgen-ovaries': pcos17AndrogenOvaries,
  'pcos-17-androgen-ovulatory': pcos17AndrogenOvulatory,
  'pcos-18-androgen-ovaries': pcos18AndrogenOvaries,
  'pcos-not-met': pcosNotMet,
  'pcos-unknown-features': pcosUnknownFeatures,
  'range-differs': rangeDiffers,
  'range-one-limit': rangeOneLimit,
  'range-used': rangeUsed,
  'vignette-3-tsh-raised': vignette3TshRaised,
  'vignette-5-tubal-blocked': vignette5TubalBlocked,
  'vignette-5-tubal-open': vignette5TubalOpen,
  'vignette-7-semen-outside': vignette7SemenOutside,
  'fsh-beside-estradiol': fshBesideEstradiol,
  'pcos-testosterone-within-range': pcosTestosteroneWithinRange,
  'vignette-7-tubal-unclear': vignette7TubalUnclear,
  'two-performed': twoPerformed,
} as unknown as Readonly<Record<string, AssessmentResponse>>;
