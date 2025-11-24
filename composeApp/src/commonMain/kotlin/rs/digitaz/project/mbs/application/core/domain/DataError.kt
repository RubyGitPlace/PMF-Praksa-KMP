package rs.digitaz.project.mbs.application.core.domain
sealed interface DataError: Error {
    enum class Remote: DataError {
        REQUEST_TIMEOUT,
        BAD_REQUEST,
        TOO_MANY_REQUESTS,
        NO_INTERNET,
        SERVER_SIDE_ERROR,
        SERIALIZATION_ERROR,
        UNAUTHORIZED,
        UNKNOWN
    }

    enum class Local: DataError {
        DISK_FULL,
        UNKNOWN
    }
}
