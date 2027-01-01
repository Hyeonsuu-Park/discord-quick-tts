package io.github.phs314.quicktts.bot.identity.application.port.in;

import io.github.phs314.quicktts.bot.identity.application.port.in.dto.DeviceDto;
import io.github.phs314.quicktts.bot.identity.application.port.in.query.GetDevicesQuery;
import java.util.List;

public interface GetDevicesUseCase {

    List<DeviceDto> getDevices(GetDevicesQuery query);
}
