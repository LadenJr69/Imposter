package com.example.ui.theme

import androidx.compose.material.icons.materialIcon
import androidx.compose.material.icons.materialPath
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Lightweight inline Material vector icons replacing `material-icons-extended`
 * to keep APK size small and eliminate heavy icon-library classloading.
 */
object AppIcons {
    val Visibility: ImageVector by lazy {
        materialIcon(name = "Visibility") {
            materialPath {
                moveTo(12f, 4.5f)
                curveTo(7f, 4.5f, 2.73f, 7.61f, 1f, 12f)
                curveTo(2.73f, 16.39f, 7f, 19.5f, 12f, 19.5f)
                reflectiveCurveTo(21.27f, 16.39f, 23f, 12f)
                curveTo(21.27f, 7.61f, 17f, 4.5f, 12f, 4.5f)
                close()
                moveTo(12f, 17f)
                curveTo(9.24f, 17f, 7f, 14.76f, 7f, 12f)
                reflectiveCurveTo(9.24f, 7f, 12f, 7f)
                reflectiveCurveTo(17f, 9.24f, 17f, 12f)
                reflectiveCurveTo(14.76f, 17f, 12f, 17f)
                close()
                moveTo(12f, 9f)
                curveTo(10.34f, 9f, 9f, 10.34f, 9f, 12f)
                reflectiveCurveTo(10.34f, 15f, 12f, 15f)
                reflectiveCurveTo(15f, 13.66f, 15f, 12f)
                reflectiveCurveTo(13.66f, 9f, 12f, 9f)
                close()
            }
        }
    }

    val VisibilityOff: ImageVector by lazy {
        materialIcon(name = "VisibilityOff") {
            materialPath {
                moveTo(12f, 7f)
                curveTo(14.76f, 7f, 17f, 9.24f, 17f, 12f)
                curveTo(17f, 12.65f, 16.87f, 13.26f, 16.64f, 13.83f)
                lineTo(19.56f, 16.75f)
                curveTo(21.07f, 15.49f, 22.26f, 13.86f, 23f, 12f)
                curveTo(21.27f, 7.61f, 17f, 4.5f, 12f, 4.5f)
                curveTo(10.6f, 4.5f, 9.26f, 4.75f, 8.02f, 5.2f)
                lineTo(10.17f, 7.36f)
                curveTo(10.74f, 7.13f, 11.35f, 7f, 12f, 7f)
                close()
                moveTo(2f, 4.27f)
                lineTo(4.28f, 6.55f)
                lineTo(4.74f, 7.01f)
                curveTo(3.08f, 8.3f, 1.78f, 10.02f, 1f, 12f)
                curveTo(2.73f, 16.39f, 7f, 19.5f, 12f, 19.5f)
                curveTo(13.55f, 19.5f, 15.03f, 19.2f, 16.38f, 18.66f)
                lineTo(16.8f, 19.08f)
                lineTo(19.73f, 22f)
                lineTo(21f, 20.73f)
                lineTo(3.27f, 3f)
                lineTo(2f, 4.27f)
                close()
                moveTo(7.53f, 9.8f)
                lineTo(9.08f, 11.35f)
                curveTo(9.03f, 11.56f, 9f, 11.78f, 9f, 12f)
                curveTo(9f, 13.66f, 10.34f, 15f, 12f, 15f)
                curveTo(12.22f, 15f, 12.44f, 14.97f, 12.65f, 14.92f)
                lineTo(14.2f, 16.47f)
                curveTo(13.53f, 16.8f, 12.79f, 17f, 12f, 17f)
                curveTo(9.24f, 17f, 7f, 14.76f, 7f, 12f)
                curveTo(7f, 11.21f, 7.2f, 10.47f, 7.53f, 9.8f)
                close()
            }
        }
    }

    val ErrorOutline: ImageVector by lazy {
        materialIcon(name = "ErrorOutline") {
            materialPath {
                moveTo(11f, 15f)
                horizontalLineTo(13f)
                verticalLineTo(17f)
                horizontalLineTo(11f)
                close()
                moveTo(11f, 7f)
                horizontalLineTo(13f)
                verticalLineTo(13f)
                horizontalLineTo(11f)
                close()
                moveTo(12f, 2f)
                curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                reflectiveCurveTo(6.48f, 22f, 12f, 22f)
                reflectiveCurveTo(22f, 17.52f, 22f, 12f)
                reflectiveCurveTo(17.52f, 2f, 12f, 2f)
                close()
                moveTo(12f, 20f)
                curveTo(7.59f, 20f, 4f, 16.41f, 4f, 12f)
                reflectiveCurveTo(7.59f, 4f, 12f, 4f)
                reflectiveCurveTo(20f, 7.59f, 20f, 12f)
                reflectiveCurveTo(16.41f, 20f, 12f, 20f)
                close()
            }
        }
    }

    val Timer: ImageVector by lazy {
        materialIcon(name = "Timer") {
            materialPath {
                moveTo(15f, 1f)
                horizontalLineTo(9f)
                verticalLineTo(3f)
                horizontalLineTo(15f)
                verticalLineTo(1f)
                close()
                moveTo(11f, 14f)
                horizontalLineTo(13f)
                verticalLineTo(8f)
                horizontalLineTo(11f)
                verticalLineTo(14f)
                close()
                moveTo(19.03f, 7.39f)
                lineTo(20.45f, 5.97f)
                curveTo(20.02f, 5.46f, 19.55f, 4.98f, 19.04f, 4.56f)
                lineTo(17.62f, 5.98f)
                curveTo(16.07f, 4.74f, 14.12f, 4f, 12f, 4f)
                curveTo(7.03f, 4f, 3f, 8.03f, 3f, 13f)
                reflectiveCurveTo(7.03f, 22f, 12f, 22f)
                reflectiveCurveTo(21f, 17.97f, 21f, 13f)
                curveTo(21f, 10.88f, 20.26f, 8.93f, 19.03f, 7.39f)
                close()
                moveTo(12f, 20f)
                curveTo(8.13f, 20f, 5f, 16.87f, 5f, 13f)
                reflectiveCurveTo(8.13f, 6f, 12f, 6f)
                reflectiveCurveTo(19f, 9.13f, 19f, 13f)
                reflectiveCurveTo(15.87f, 20f, 12f, 20f)
                close()
            }
        }
    }

    val Groups: ImageVector by lazy {
        materialIcon(name = "Groups") {
            materialPath {
                moveTo(16f, 11f)
                curveTo(17.66f, 11f, 18.99f, 9.66f, 18.99f, 8f)
                reflectiveCurveTo(17.66f, 5f, 16f, 5f)
                curveTo(14.34f, 5f, 13f, 6.34f, 13f, 8f)
                reflectiveCurveTo(14.34f, 11f, 16f, 11f)
                close()
                moveTo(8f, 11f)
                curveTo(9.66f, 11f, 10.99f, 9.66f, 10.99f, 8f)
                reflectiveCurveTo(9.66f, 5f, 8f, 5f)
                curveTo(6.34f, 5f, 5f, 6.34f, 5f, 8f)
                reflectiveCurveTo(6.34f, 11f, 8f, 11f)
                close()
                moveTo(8f, 13f)
                curveTo(5.67f, 13f, 1f, 14.17f, 1f, 16.5f)
                verticalLineTo(19f)
                horizontalLineTo(15f)
                verticalLineTo(16.5f)
                curveTo(15f, 14.17f, 10.33f, 13f, 8f, 13f)
                close()
                moveTo(16f, 13f)
                curveTo(15.71f, 13f, 15.38f, 13.02f, 15.03f, 13.05f)
                curveTo(16.19f, 13.89f, 17f, 15.02f, 17f, 16.5f)
                verticalLineTo(19f)
                horizontalLineTo(23f)
                verticalLineTo(16.5f)
                curveTo(23f, 14.17f, 18.33f, 13f, 16f, 13f)
                close()
            }
        }
    }

    val AddCircleOutline: ImageVector by lazy {
        materialIcon(name = "AddCircleOutline") {
            materialPath {
                moveTo(13f, 7f)
                horizontalLineTo(11f)
                verticalLineTo(11f)
                horizontalLineTo(7f)
                verticalLineTo(13f)
                horizontalLineTo(11f)
                verticalLineTo(17f)
                horizontalLineTo(13f)
                verticalLineTo(13f)
                horizontalLineTo(17f)
                verticalLineTo(11f)
                horizontalLineTo(13f)
                verticalLineTo(7f)
                close()
                moveTo(12f, 2f)
                curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                reflectiveCurveTo(6.48f, 22f, 12f, 22f)
                reflectiveCurveTo(22f, 17.52f, 22f, 12f)
                reflectiveCurveTo(17.52f, 2f, 12f, 2f)
                close()
                moveTo(12f, 20f)
                curveTo(7.59f, 20f, 4f, 16.41f, 4f, 12f)
                reflectiveCurveTo(7.59f, 4f, 12f, 4f)
                reflectiveCurveTo(20f, 7.59f, 20f, 12f)
                reflectiveCurveTo(16.41f, 20f, 12f, 20f)
                close()
            }
        }
    }

    val Login: ImageVector by lazy {
        materialIcon(name = "Login", autoMirror = true) {
            materialPath {
                moveTo(11f, 7f)
                lineTo(9.6f, 8.4f)
                lineTo(12.2f, 11f)
                horizontalLineTo(2f)
                verticalLineTo(13f)
                horizontalLineTo(12.2f)
                lineTo(9.6f, 15.6f)
                lineTo(11f, 17f)
                lineTo(16f, 12f)
                lineTo(11f, 7f)
                close()
                moveTo(20f, 19f)
                horizontalLineTo(12f)
                verticalLineTo(21f)
                horizontalLineTo(20f)
                curveTo(21.1f, 21f, 22f, 20.1f, 22f, 19f)
                verticalLineTo(5f)
                curveTo(22f, 3.9f, 21.1f, 3f, 20f, 3f)
                horizontalLineTo(12f)
                verticalLineTo(5f)
                horizontalLineTo(20f)
                verticalLineTo(19f)
                close()
            }
        }
    }

    val Logout: ImageVector by lazy {
        materialIcon(name = "Logout", autoMirror = true) {
            materialPath {
                moveTo(17f, 7f)
                lineTo(15.59f, 8.41f)
                lineTo(18.17f, 11f)
                horizontalLineTo(8f)
                verticalLineTo(13f)
                horizontalLineTo(18.17f)
                lineTo(15.59f, 15.58f)
                lineTo(17f, 17f)
                lineTo(22f, 12f)
                lineTo(17f, 7f)
                close()
                moveTo(4f, 5f)
                horizontalLineTo(12f)
                verticalLineTo(3f)
                horizontalLineTo(4f)
                curveTo(2.9f, 3f, 2f, 3.9f, 2f, 5f)
                verticalLineTo(19f)
                curveTo(2f, 20.1f, 2.9f, 21f, 4f, 21f)
                horizontalLineTo(12f)
                verticalLineTo(19f)
                horizontalLineTo(4f)
                verticalLineTo(5f)
                close()
            }
        }
    }

    val HelpOutline: ImageVector by lazy {
        materialIcon(name = "HelpOutline", autoMirror = true) {
            materialPath {
                moveTo(11f, 18f)
                horizontalLineTo(13f)
                verticalLineTo(16f)
                horizontalLineTo(11f)
                verticalLineTo(18f)
                close()
                moveTo(12f, 2f)
                curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                reflectiveCurveTo(6.48f, 22f, 12f, 22f)
                reflectiveCurveTo(22f, 17.52f, 22f, 12f)
                reflectiveCurveTo(17.52f, 2f, 12f, 2f)
                close()
                moveTo(12f, 20f)
                curveTo(7.59f, 20f, 4f, 16.41f, 4f, 12f)
                reflectiveCurveTo(7.59f, 4f, 12f, 4f)
                reflectiveCurveTo(20f, 7.59f, 20f, 12f)
                reflectiveCurveTo(16.41f, 20f, 12f, 20f)
                close()
                moveTo(12f, 6f)
                curveTo(9.79f, 6f, 8f, 7.79f, 8f, 10f)
                horizontalLineTo(10f)
                curveTo(10f, 8.9f, 10.9f, 8f, 12f, 8f)
                reflectiveCurveTo(14f, 8.9f, 14f, 10f)
                curveTo(14f, 12f, 11f, 11.75f, 11f, 15f)
                horizontalLineTo(13f)
                curveTo(13f, 12.75f, 16f, 12.5f, 16f, 10f)
                curveTo(16f, 7.79f, 14.21f, 6f, 12f, 6f)
                close()
            }
        }
    }

    val Upload: ImageVector by lazy {
        materialIcon(name = "Upload") {
            materialPath {
                moveTo(5f, 20f)
                horizontalLineTo(19f)
                verticalLineTo(18f)
                horizontalLineTo(5f)
                verticalLineTo(20f)
                close()
                moveTo(5f, 10f)
                horizontalLineTo(9f)
                verticalLineTo(16f)
                horizontalLineTo(15f)
                verticalLineTo(10f)
                horizontalLineTo(19f)
                lineTo(12f, 3f)
                lineTo(5f, 10f)
                close()
            }
        }
    }

    val Download: ImageVector by lazy {
        materialIcon(name = "Download") {
            materialPath {
                moveTo(5f, 20f)
                horizontalLineTo(19f)
                verticalLineTo(18f)
                horizontalLineTo(5f)
                verticalLineTo(20f)
                close()
                moveTo(19f, 9f)
                horizontalLineTo(15f)
                verticalLineTo(3f)
                horizontalLineTo(9f)
                verticalLineTo(9f)
                horizontalLineTo(5f)
                lineTo(12f, 16f)
                lineTo(19f, 9f)
                close()
            }
        }
    }

    val RestartAlt: ImageVector by lazy {
        materialIcon(name = "RestartAlt") {
            materialPath {
                moveTo(12f, 5f)
                verticalLineTo(2f)
                lineTo(8f, 6f)
                lineTo(12f, 10f)
                verticalLineTo(7f)
                curveTo(15.31f, 7f, 18f, 9.69f, 18f, 13f)
                curveTo(18f, 16.31f, 15.31f, 19f, 12f, 19f)
                reflectiveCurveTo(6f, 16.31f, 6f, 13f)
                horizontalLineTo(4f)
                curveTo(4f, 17.42f, 7.58f, 21f, 12f, 21f)
                reflectiveCurveTo(20f, 17.42f, 20f, 13f)
                curveTo(20f, 8.58f, 16.42f, 5f, 12f, 5f)
                close()
            }
        }
    }

    val MeetingRoom: ImageVector by lazy {
        materialIcon(name = "MeetingRoom") {
            materialPath {
                moveTo(14f, 6f)
                verticalLineTo(21f)
                horizontalLineTo(3f)
                verticalLineTo(19f)
                horizontalLineTo(5f)
                verticalLineTo(3f)
                horizontalLineTo(14f)
                verticalLineTo(4f)
                horizontalLineTo(19f)
                verticalLineTo(19f)
                horizontalLineTo(21f)
                verticalLineTo(21f)
                horizontalLineTo(17f)
                verticalLineTo(6f)
                horizontalLineTo(14f)
                close()
                moveTo(10f, 11f)
                verticalLineTo(13f)
                horizontalLineTo(12f)
                verticalLineTo(11f)
                horizontalLineTo(10f)
                close()
            }
        }
    }

    val Key: ImageVector by lazy {
        materialIcon(name = "Key") {
            materialPath {
                moveTo(12.65f, 10f)
                curveTo(11.83f, 7.67f, 9.61f, 6f, 7f, 6f)
                curveTo(3.69f, 6f, 1f, 8.69f, 1f, 12f)
                reflectiveCurveTo(3.69f, 18f, 7f, 18f)
                curveTo(9.61f, 18f, 11.83f, 16.33f, 12.65f, 14f)
                horizontalLineTo(17f)
                verticalLineTo(18f)
                horizontalLineTo(21f)
                verticalLineTo(14f)
                horizontalLineTo(23f)
                verticalLineTo(10f)
                horizontalLineTo(12.65f)
                close()
                moveTo(7f, 14f)
                curveTo(5.9f, 14f, 5f, 13.1f, 5f, 12f)
                reflectiveCurveTo(5.9f, 10f, 7f, 10f)
                reflectiveCurveTo(9f, 10.9f, 9f, 12f)
                reflectiveCurveTo(8.1f, 14f, 7f, 14f)
                close()
            }
        }
    }

    val Leaderboard: ImageVector by lazy {
        materialIcon(name = "Leaderboard") {
            materialPath {
                moveTo(7.5f, 21f)
                horizontalLineTo(2f)
                verticalLineTo(9f)
                horizontalLineTo(7.5f)
                verticalLineTo(21f)
                close()
                moveTo(14.75f, 3f)
                horizontalLineTo(9.25f)
                verticalLineTo(21f)
                horizontalLineTo(14.75f)
                verticalLineTo(3f)
                close()
                moveTo(22f, 11f)
                horizontalLineTo(16.5f)
                verticalLineTo(21f)
                horizontalLineTo(22f)
                verticalLineTo(11f)
                close()
            }
        }
    }

    val ContentCopy: ImageVector by lazy {
        materialIcon(name = "ContentCopy") {
            materialPath {
                moveTo(16f, 1f)
                horizontalLineTo(4f)
                curveTo(2.9f, 1f, 2f, 1.9f, 2f, 3f)
                verticalLineTo(17f)
                horizontalLineTo(4f)
                verticalLineTo(3f)
                horizontalLineTo(16f)
                verticalLineTo(1f)
                close()
                moveTo(19f, 5f)
                horizontalLineTo(8f)
                curveTo(6.9f, 5f, 6f, 5.9f, 6f, 7f)
                verticalLineTo(21f)
                curveTo(6f, 22.1f, 6.9f, 23f, 8f, 23f)
                horizontalLineTo(19f)
                curveTo(20.1f, 23f, 21f, 22.1f, 21f, 21f)
                verticalLineTo(7f)
                curveTo(21f, 5.9f, 20.1f, 5f, 19f, 5f)
                close()
                moveTo(19f, 21f)
                horizontalLineTo(8f)
                verticalLineTo(7f)
                horizontalLineTo(19f)
                verticalLineTo(21f)
                close()
            }
        }
    }

    val HowToVote: ImageVector by lazy {
        materialIcon(name = "HowToVote") {
            materialPath {
                moveTo(18f, 13f)
                horizontalLineTo(17.32f)
                lineTo(15.32f, 15f)
                horizontalLineTo(17.23f)
                lineTo(19f, 17f)
                horizontalLineTo(5f)
                lineTo(6.78f, 15f)
                horizontalLineTo(8.83f)
                lineTo(6.83f, 13f)
                horizontalLineTo(6f)
                lineTo(3f, 16f)
                verticalLineTo(20f)
                curveTo(3f, 21.1f, 3.89f, 22f, 5f, 22f)
                horizontalLineTo(19f)
                curveTo(20.1f, 22f, 21f, 21.1f, 21f, 20f)
                verticalLineTo(16f)
                lineTo(18f, 13f)
                close()
                moveTo(17f, 7.95f)
                lineTo(12.05f, 12.9f)
                lineTo(8.51f, 9.36f)
                lineTo(13.46f, 4.41f)
                lineTo(17f, 7.95f)
                close()
            }
        }
    }

    val Gavel: ImageVector by lazy {
        materialIcon(name = "Gavel") {
            materialPath {
                moveTo(1f, 21f)
                horizontalLineTo(13f)
                verticalLineTo(23f)
                horizontalLineTo(1f)
                close()
                moveTo(5.24f, 8.07f)
                lineTo(8.07f, 5.24f)
                lineTo(22.21f, 19.38f)
                lineTo(19.38f, 22.21f)
                close()
                moveTo(12.32f, 1f)
                lineTo(17.98f, 6.66f)
                lineTo(15.15f, 9.49f)
                lineTo(9.49f, 3.83f)
                close()
                moveTo(3.83f, 9.49f)
                lineTo(9.49f, 15.15f)
                lineTo(6.66f, 17.98f)
                lineTo(1f, 12.32f)
                close()
            }
        }
    }

    val Psychology: ImageVector by lazy {
        materialIcon(name = "Psychology") {
            materialPath {
                moveTo(13f, 8.57f)
                curveTo(13.8f, 8.57f, 14.43f, 7.94f, 14.43f, 7.14f)
                reflectiveCurveTo(13.8f, 5.71f, 13f, 5.71f)
                reflectiveCurveTo(11.57f, 6.35f, 11.57f, 7.14f)
                reflectiveCurveTo(12.2f, 8.57f, 13f, 8.57f)
                close()
                moveTo(12f, 2f)
                curveTo(7.58f, 2f, 4f, 5.58f, 4f, 10f)
                curveTo(4f, 12.39f, 5.05f, 14.53f, 6.72f, 16f)
                verticalLineTo(21f)
                horizontalLineTo(15.72f)
                verticalLineTo(18f)
                horizontalLineTo(17.72f)
                curveTo(18.82f, 18f, 19.72f, 17.1f, 19.72f, 16f)
                verticalLineTo(13f)
                lineTo(21.72f, 12f)
                lineTo(19.72f, 9.2f)
                curveTo(19.35f, 5.15f, 16.03f, 2f, 12f, 2f)
                close()
            }
        }
    }

    val EmojiEvents: ImageVector by lazy {
        materialIcon(name = "EmojiEvents") {
            materialPath {
                moveTo(19f, 5f)
                horizontalLineTo(17f)
                verticalLineTo(3f)
                horizontalLineTo(7f)
                verticalLineTo(5f)
                horizontalLineTo(5f)
                curveTo(3.9f, 5f, 3f, 5.9f, 3f, 7f)
                verticalLineTo(8f)
                curveTo(3f, 10.55f, 4.92f, 12.63f, 7.39f, 12.94f)
                curveTo(8.02f, 14.44f, 9.37f, 15.57f, 11f, 15.9f)
                verticalLineTo(19f)
                horizontalLineTo(7f)
                verticalLineTo(21f)
                horizontalLineTo(17f)
                verticalLineTo(19f)
                horizontalLineTo(13f)
                verticalLineTo(15.9f)
                curveTo(14.63f, 15.57f, 15.98f, 14.44f, 16.61f, 12.94f)
                curveTo(19.08f, 12.63f, 21f, 10.55f, 21f, 8f)
                verticalLineTo(7f)
                curveTo(21f, 5.9f, 20.1f, 5f, 19f, 5f)
                close()
                moveTo(5f, 8f)
                verticalLineTo(7f)
                horizontalLineTo(7f)
                verticalLineTo(10.82f)
                curveTo(5.84f, 10.4f, 5f, 9.3f, 5f, 8f)
                close()
                moveTo(19f, 8f)
                curveTo(19f, 9.3f, 18.16f, 10.4f, 17f, 10.82f)
                verticalLineTo(7f)
                horizontalLineTo(19f)
                verticalLineTo(8f)
                close()
            }
        }
    }

    val MenuBook: ImageVector by lazy {
        materialIcon(name = "MenuBook", autoMirror = true) {
            materialPath {
                moveTo(21f, 5f)
                curveTo(19.89f, 4.65f, 18.67f, 4.5f, 17.5f, 4.5f)
                curveTo(15.55f, 4.5f, 13.45f, 4.9f, 12f, 6f)
                curveTo(10.55f, 4.9f, 8.45f, 4.5f, 6.5f, 4.5f)
                curveTo(4.55f, 4.5f, 2.45f, 4.9f, 1f, 6f)
                verticalLineTo(20.65f)
                curveTo(1f, 20.9f, 1.25f, 21.15f, 1.5f, 21.15f)
                curveTo(1.6f, 21.15f, 1.65f, 21.1f, 1.75f, 21.1f)
                curveTo(3.1f, 20.45f, 5.05f, 20f, 6.5f, 20f)
                curveTo(8.45f, 20f, 10.55f, 20.4f, 12f, 21.5f)
                curveTo(13.35f, 20.65f, 15.8f, 20f, 17.5f, 20f)
                curveTo(19.15f, 20f, 20.85f, 20.3f, 22.25f, 21.05f)
                curveTo(22.35f, 21.1f, 22.4f, 21.1f, 22.5f, 21.1f)
                curveTo(22.75f, 21.1f, 23f, 20.85f, 23f, 20.6f)
                verticalLineTo(6f)
                curveTo(22.4f, 5.55f, 21.75f, 5.25f, 21f, 5f)
                close()
                moveTo(21f, 18.5f)
                curveTo(19.9f, 18.15f, 18.7f, 18f, 17.5f, 18f)
                curveTo(15.8f, 18f, 13.35f, 18.65f, 12f, 19.5f)
                verticalLineTo(8f)
                curveTo(13.35f, 7.15f, 15.8f, 6.5f, 17.5f, 6.5f)
                curveTo(18.7f, 6.5f, 19.9f, 6.65f, 21f, 7f)
                verticalLineTo(18.5f)
                close()
            }
        }
    }

    val Public: ImageVector by lazy {
        materialIcon(name = "Public") {
            materialPath {
                moveTo(12f, 2f)
                curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                reflectiveCurveTo(6.48f, 22f, 12f, 22f)
                reflectiveCurveTo(22f, 17.52f, 22f, 12f)
                reflectiveCurveTo(17.52f, 2f, 12f, 2f)
                close()
                moveTo(11f, 19.93f)
                curveTo(7.05f, 19.44f, 4f, 16.08f, 4f, 12f)
                curveTo(4f, 11.38f, 4.08f, 10.79f, 4.21f, 10.21f)
                lineTo(9f, 15f)
                verticalLineTo(16f)
                curveTo(9f, 17.1f, 9.9f, 18f, 11f, 18f)
                verticalLineTo(19.93f)
                close()
                moveTo(17.9f, 17.39f)
                curveTo(17.64f, 16.58f, 16.9f, 16f, 16f, 16f)
                horizontalLineTo(15f)
                verticalLineTo(13f)
                curveTo(15f, 12.45f, 14.55f, 12f, 14f, 12f)
                horizontalLineTo(8f)
                verticalLineTo(10f)
                horizontalLineTo(10f)
                curveTo(10.55f, 10f, 11f, 9.55f, 11f, 9f)
                verticalLineTo(7f)
                horizontalLineTo(13f)
                curveTo(14.1f, 7f, 15f, 6.1f, 15f, 5f)
                verticalLineTo(4.59f)
                curveTo(17.93f, 5.78f, 20f, 8.65f, 20f, 12f)
                curveTo(20f, 14.08f, 19.2f, 15.97f, 17.9f, 17.39f)
                close()
            }
        }
    }

    val AutoAwesome: ImageVector by lazy {
        materialIcon(name = "AutoAwesome") {
            materialPath {
                moveTo(19f, 9f)
                lineTo(20.25f, 6.25f)
                lineTo(23f, 5f)
                lineTo(20.25f, 3.75f)
                lineTo(19f, 1f)
                lineTo(17.75f, 3.75f)
                lineTo(15f, 5f)
                lineTo(17.75f, 6.25f)
                close()
                moveTo(11.5f, 9.5f)
                lineTo(9f, 4f)
                lineTo(6.5f, 9.5f)
                lineTo(1f, 12f)
                lineTo(6.5f, 14.5f)
                lineTo(9f, 20f)
                lineTo(11.5f, 14.5f)
                lineTo(17f, 12f)
                close()
                moveTo(19f, 15f)
                lineTo(17.75f, 17.75f)
                lineTo(15f, 19f)
                lineTo(17.75f, 20.25f)
                lineTo(19f, 23f)
                lineTo(20.25f, 20.25f)
                lineTo(23f, 19f)
                lineTo(20.25f, 17.75f)
                close()
            }
        }
    }

    val Verified: ImageVector by lazy {
        materialIcon(name = "Verified") {
            materialPath {
                moveTo(23f, 12f)
                lineTo(20.56f, 9.22f)
                lineTo(20.9f, 5.54f)
                lineTo(17.29f, 4.72f)
                lineTo(15.4f, 1.54f)
                lineTo(12f, 3f)
                lineTo(8.6f, 1.54f)
                lineTo(6.71f, 4.72f)
                lineTo(3.1f, 5.53f)
                lineTo(3.44f, 9.21f)
                lineTo(1f, 12f)
                lineTo(3.44f, 14.78f)
                lineTo(3.1f, 18.47f)
                lineTo(6.71f, 19.29f)
                lineTo(8.6f, 22.47f)
                lineTo(12f, 21f)
                lineTo(15.4f, 22.46f)
                lineTo(17.29f, 19.28f)
                lineTo(20.9f, 18.46f)
                lineTo(20.56f, 14.78f)
                lineTo(23f, 12f)
                close()
                moveTo(10f, 17f)
                lineTo(6f, 13f)
                lineTo(7.41f, 11.59f)
                lineTo(10f, 14.17f)
                lineTo(16.59f, 7.58f)
                lineTo(18f, 9f)
                lineTo(10f, 17f)
                close()
            }
        }
    }

    val AdminPanelSettings: ImageVector by lazy {
        materialIcon(name = "AdminPanelSettings") {
            materialPath {
                moveTo(12f, 1f)
                lineTo(3f, 5f)
                verticalLineTo(11f)
                curveTo(3f, 16.55f, 6.84f, 21.74f, 12f, 23f)
                curveTo(17.16f, 21.74f, 21f, 16.55f, 21f, 11f)
                verticalLineTo(5f)
                lineTo(12f, 1f)
                close()
                moveTo(12f, 11.99f)
                horizontalLineTo(19f)
                curveTo(18.47f, 16.11f, 15.72f, 19.78f, 12f, 20.93f)
                verticalLineTo(12f)
                horizontalLineTo(5f)
                verticalLineTo(6.3f)
                lineTo(12f, 3.19f)
                verticalLineTo(11.99f)
                close()
            }
        }
    }

    val EditNote: ImageVector by lazy {
        materialIcon(name = "EditNote") {
            materialPath {
                moveTo(3f, 10f)
                horizontalLineTo(14f)
                verticalLineTo(12f)
                horizontalLineTo(3f)
                verticalLineTo(10f)
                close()
                moveTo(3f, 6f)
                horizontalLineTo(14f)
                verticalLineTo(8f)
                horizontalLineTo(3f)
                verticalLineTo(6f)
                close()
                moveTo(3f, 14f)
                horizontalLineTo(10f)
                verticalLineTo(16f)
                horizontalLineTo(3f)
                verticalLineTo(14f)
                close()
                moveTo(18.01f, 12.87f)
                lineTo(18.72f, 12.16f)
                curveTo(19.11f, 11.77f, 19.74f, 11.77f, 20.13f, 12.16f)
                lineTo(20.84f, 12.87f)
                curveTo(21.23f, 13.26f, 21.23f, 13.89f, 20.84f, 14.28f)
                lineTo(20.13f, 14.99f)
                lineTo(18.01f, 12.87f)
                close()
                moveTo(17.3f, 13.58f)
                lineTo(12f, 18.88f)
                verticalLineTo(21f)
                horizontalLineTo(14.12f)
                lineTo(19.42f, 15.7f)
                lineTo(17.3f, 13.58f)
                close()
            }
        }
    }

    val RecordVoiceOver: ImageVector by lazy {
        materialIcon(name = "RecordVoiceOver") {
            materialPath {
                moveTo(9f, 13f)
                curveTo(11.21f, 13f, 13f, 11.21f, 13f, 9f)
                reflectiveCurveTo(11.21f, 5f, 9f, 5f)
                reflectiveCurveTo(5f, 6.79f, 5f, 9f)
                reflectiveCurveTo(6.79f, 13f, 9f, 13f)
                close()
                moveTo(9f, 15f)
                curveTo(6.33f, 15f, 1f, 16.34f, 1f, 19f)
                verticalLineTo(21f)
                horizontalLineTo(17f)
                verticalLineTo(19f)
                curveTo(17f, 16.34f, 11.67f, 15f, 9f, 15f)
                close()
                moveTo(16.76f, 5.36f)
                lineTo(15.08f, 7.05f)
                curveTo(15.92f, 8.21f, 15.92f, 9.76f, 15.08f, 10.94f)
                lineTo(16.76f, 12.63f)
                curveTo(18.78f, 10.48f, 18.78f, 7.51f, 16.76f, 5.36f)
                close()
                moveTo(20.07f, 2f)
                lineTo(18.44f, 3.63f)
                curveTo(21.21f, 6.69f, 21.21f, 11.3f, 18.44f, 14.37f)
                lineTo(20.07f, 16f)
                curveTo(23.97f, 12.1f, 23.97f, 5.9f, 20.07f, 2f)
                close()
            }
        }
    }

    val Pause: ImageVector by lazy {
        materialIcon(name = "Pause") {
            materialPath {
                moveTo(6f, 19f)
                horizontalLineTo(10f)
                verticalLineTo(5f)
                horizontalLineTo(6f)
                verticalLineTo(19f)
                close()
                moveTo(14f, 5f)
                verticalLineTo(19f)
                horizontalLineTo(18f)
                verticalLineTo(5f)
                horizontalLineTo(14f)
                close()
            }
        }
    }

    val Forum: ImageVector by lazy {
        materialIcon(name = "Forum") {
            materialPath {
                moveTo(21f, 6f)
                horizontalLineTo(19f)
                verticalLineTo(15f)
                horizontalLineTo(6f)
                verticalLineTo(17f)
                curveTo(6f, 17.55f, 6.45f, 18f, 7f, 18f)
                horizontalLineTo(18f)
                lineTo(22f, 22f)
                verticalLineTo(7f)
                curveTo(22f, 6.45f, 21.55f, 6f, 21f, 6f)
                close()
                moveTo(17f, 12f)
                verticalLineTo(3f)
                curveTo(17f, 2.45f, 16.55f, 2f, 16f, 2f)
                horizontalLineTo(3f)
                curveTo(2.45f, 2f, 2f, 2.45f, 2f, 3f)
                verticalLineTo(17f)
                lineTo(6f, 13f)
                horizontalLineTo(16f)
                curveTo(16.55f, 13f, 17f, 12.55f, 17f, 12f)
                close()
            }
        }
    }
}
