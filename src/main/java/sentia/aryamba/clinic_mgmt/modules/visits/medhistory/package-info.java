/**
 * Medical history storage reference rules.
 *
 * <p><b>OBSTETRICS</b></p>
 * <ul>
 *   <li>Patient medical history is stored and queried by <b>pregnancyEpisodeId</b>.</li>
 *   <li>The source value is the pregnancy episode ID, not the pregnancy episode number.</li>
 *   <li><b>visitId</b> is not used for {@code patient_med_history} reads or writes in obstetrics.</li>
 *   <li>Current medications stay in prescriptions and remain visit-number based.</li>
 * </ul>
 *
 * <p><b>GYNAE</b></p>
 * <ul>
 *   <li>Patient medical history snapshots are stored in {@code patient_med_history.visit_id} using
 *       the gyne <b>visitHeaderId</b>.</li>
 *   <li>The following categories are visit-scoped snapshots:
 *     <ul>
 *       <li>{@code PAST_MEDICAL_HISTORY}</li>
 *       <li>{@code SURGICAL_HISTORY}</li>
 *       <li>{@code FAMILY_HISTORY}</li>
 *       <li>{@code PERSONAL_HISTORY}</li>
 *       <li>{@code DRUG_ALLERGIES}</li>
 *     </ul>
 *   </li>
 *   <li>Gyne current medications are not stored in {@code patient_med_history}; they stay in
 *       prescriptions and use the gyne visit number ({@code visitId}).</li>
 * </ul>
 *
 * <p><b>GYNAE create-screen copy-forward rule</b></p>
 * <ul>
 *   <li>Resolve the previous gyne visit by visit number using {@code currentVisitId - 1}.</li>
 *   <li>Load that previous visit using patient ID + previous visit number.</li>
 *   <li>Read {@code visitHeaderId} from the previous visit details response.</li>
 *   <li>Use that {@code visitHeaderId} to load the copy-forward categories:
 *     {@code PAST_MEDICAL_HISTORY}, {@code SURGICAL_HISTORY},
 *     {@code FAMILY_HISTORY}, and {@code DRUG_ALLERGIES}.</li>
 *   <li>Copied rows must be treated as new rows for the current visit, so persisted identifiers
 *       from the previous visit are not reused.</li>
 * </ul>
 */
package sentia.aryamba.clinic_mgmt.modules.visits.medhistory;
