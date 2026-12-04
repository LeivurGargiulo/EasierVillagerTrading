### Added
- Settings screen for Mod Menu + Cloth Config (Fabric).
- Left click now trades too. Left and right click can each be toggled in the config.
- Retry button on the trading screen: keeps trading the selected offer until nothing more can be traded. Out of stock does not stop it (configurable timeout).
- Hold the drop key while trading to drop the traded item on the ground.
- Configs: `tradeOnLeftClick`, `tradeOnRightClick`, `holdToRepeat`, `showRetryButton`, `retryDelayTicks`, `retryOutOfStockTimeoutTicks`, `dropKeyDropsResult`.

- Shift + click on a trade buys a whole stack (`shiftClickTradesStack`).
- `retryAttemptsPerTick` (1-10, default 3) to make Retry faster, in the settings screen.

### Changed
- A click trades once. Retry trades whole batches per attempt. Hold-to-repeat is optional and off by default.
- Shift + right click retry was replaced by the Retry button.
- Fabric builds for 26.x now target Java 25.

### Fixed
- Mouse buttons are matched with `InputConstants` instead of hardcoded numbers, so left/right click work on 26.2+ (where left is 1 and right is 3).
- No more crash when trading with a villager that has no offers.
