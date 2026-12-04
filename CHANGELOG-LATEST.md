### Added
- Settings screen for Mod Menu + Cloth Config (Fabric).
- Left click now trades too. Left and right click can each be toggled in the config.
- Retry button on the trading screen: keeps trading the selected offer until nothing more can be traded. Out of stock does not stop it (configurable timeout).
- Hold the drop key while trading to drop the traded item on the ground.
- Configs: `tradeOnLeftClick`, `tradeOnRightClick`, `holdToRepeat`, `showRetryButton`, `retryOutOfStockTimeoutTicks`, `dropKeyDropsResult`.

- Shift + click on a trade buys a whole stack (`shiftClickTradesStack`).
- `holdStartDelayTicks`: how long to hold before repeating starts, separate from the repeat speed.
- Retry uses the same speed setting as hold-to-repeat (`repeatDelayTicks`).

### Changed
- A click trades once. Retry trades whole batches per attempt. Hold-to-repeat is optional and off by default.
- Shift + right click retry was replaced by the Retry button.
- Fabric builds for 26.x now target Java 25.

### Fixed
- Mouse buttons are matched with `InputConstants` instead of hardcoded numbers, so left/right click work on 26.2+ (where left is 1 and right is 3).
- No more crash when trading with a villager that has no offers.
