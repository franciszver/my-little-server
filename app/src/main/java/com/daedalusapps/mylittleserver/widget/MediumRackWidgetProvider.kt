package com.daedalusapps.mylittleserver.widget

import android.content.Context
import android.widget.RemoteViews
import com.daedalusapps.mylittleserver.R
import com.daedalusapps.mylittleserver.save.SaveData
import com.daedalusapps.mylittleserver.sim.MeterType

class MediumRackWidgetProvider : RackWidgetProviderBase(R.layout.widget_medium) {

    override fun render(context: Context, save: SaveData): RemoteViews {
        val views = super.render(context, save)
        views.setProgressBar(
            R.id.widget_thermal_bar,
            100,
            save.rack.meters.getValue(MeterType.THERMAL).toInt(),
            false,
        )
        views.setProgressBar(
            R.id.widget_integrity_bar,
            100,
            save.rack.meters.getValue(MeterType.INTEGRITY).toInt(),
            false,
        )
        return views
    }
}
