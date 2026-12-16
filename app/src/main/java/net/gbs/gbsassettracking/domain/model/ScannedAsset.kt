package net.gbs.gbsassettracking.domain.model

data class ScannedAsset (
    var inventoryScanId: Int? = null,
    var assetData: Asset,
)