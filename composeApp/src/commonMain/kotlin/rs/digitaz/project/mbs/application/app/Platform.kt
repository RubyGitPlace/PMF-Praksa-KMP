package rs.digitaz.project.mbs.application.app

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform