package com.example.unveildoctor.bluetooth.protocol

import com.unveil.core.protocol.UnveilProtocolV2
import java.util.UUID

/**
 * Doctor-side alias onto shared UnveilProtocolV2 constants.
 * Doctor-pull opcodes & ConsentRequestMessage have been permanently removed.
 */
object UnveilProtocol {
    val UNVEIL_SERVICE_UUID: UUID = UnveilProtocolV2.SERVICE_UUID_V2
    val CONTROL_CHAR_UUID: UUID = UnveilProtocolV2.CHAR_CONTROL_NOTIFY_UUID
    val DATA_CHAR_UUID: UUID = UnveilProtocolV2.CHAR_DATA_STREAM_UUID
    val CCCD_UUID: UUID = UnveilProtocolV2.CCCD_UUID
    const val PROTOCOL_VERSION = 2
}
