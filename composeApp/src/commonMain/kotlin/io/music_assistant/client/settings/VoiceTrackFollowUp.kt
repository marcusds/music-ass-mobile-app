package io.music_assistant.client.settings

/**
 * What plays after a single track that a voice request ("play X by Y") started in the car.
 *
 * - [CONTINUE_QUEUE]: the track goes into the current queue (`play`), so the old queue continues.
 * - [ALBUM]: the track's album replaces the queue and starts at the track.
 * - [ARTIST]: the track, then the artist's other tracks in random order, replace the queue.
 * - [RADIO]: the track replaces the queue in radio mode, so the server adds similar tracks.
 */
enum class VoiceTrackFollowUp { CONTINUE_QUEUE, ALBUM, ARTIST, RADIO }
