package team.retum.common.enums

import team.retum.common.R

enum class ApplyStatus(val labelResId: Int) {
    REQUESTED(R.string.application_status_requested),
    APPROVED(R.string.application_status_approved),
    SEND(R.string.application_status_send),
    FAILED(R.string.application_status_failed),
    PASS(R.string.application_status_pass),
    REJECTED(R.string.application_status_rejected),
    FIELD_TRAIN(R.string.application_status_field_training),
    ACCEPTANCE(R.string.application_status_acceptance),
    DOC_FAILED(R.string.application_status_document_failed),
    PROCESSING(R.string.application_status_processing),
}
