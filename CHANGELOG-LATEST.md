### Added
- Settings screen for Mod Menu + Cloth Config (Fabric).
- Left click now trades too. Left and right click can each be toggled in the config.
- Retry button on the trading screen: keeps trading the selected offer until nothing more can be traded. Out of stock does not stop it (configurable timeout).
- Hold the drop key while trading to drop the traded item on the ground.
- Configs: `tradeOnLeftClick`, `tradeOnRightClick`, `holdToRepeat`, `showRetryButton`, `retryDelayTicks`, `retryOutOfStockTimeoutTicks`, `dropKeyDropsResult`.

### Changed
- Shift + right click retry was replaced by the Retry button.
- Fabric builds for 26.x now target Java 25.
