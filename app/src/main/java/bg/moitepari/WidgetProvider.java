package bg.moitepari;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

public class WidgetProvider extends AppWidgetProvider {

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) manager.updateAppWidget(id, build(context));
    }

    static void refresh(Context context) {
        AppWidgetManager m = AppWidgetManager.getInstance(context);
        int[] ids = m.getAppWidgetIds(new ComponentName(context, WidgetProvider.class));
        for (int id : ids) m.updateAppWidget(id, build(context));
    }

    private static RemoteViews build(Context c) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget);
        String total = c.getSharedPreferences("mm", Context.MODE_PRIVATE).getString("total", "—");
        v.setTextViewText(R.id.total, total);
        v.setOnClickPendingIntent(R.id.btn_expense, pending(c, "expense", 1));
        v.setOnClickPendingIntent(R.id.btn_income, pending(c, "income", 2));
        v.setOnClickPendingIntent(R.id.btn_app, pending(c, null, 3));
        v.setOnClickPendingIntent(R.id.title, pending(c, null, 3));
        return v;
    }

    private static PendingIntent pending(Context c, String add, int code) {
        Intent i = new Intent(c, MainActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        if (add != null) i.putExtra("add", add);
        return PendingIntent.getActivity(c, code, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}
