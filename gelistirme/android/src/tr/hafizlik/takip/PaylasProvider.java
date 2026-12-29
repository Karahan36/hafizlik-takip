package tr.hafizlik.takip;

import android.content.*;
import android.database.*;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.*;

/** Serves only the last shared file, read-only, to the app the user picks. */
public class PaylasProvider extends ContentProvider {
    private static File klasor(Context c) { return new File(c.getCacheDir(), "paylas"); }

    static Uri yaz(Context c, String ad, byte[] veri) throws IOException {
        File d = klasor(c);
        d.mkdirs();
        File[] eski = d.listFiles();
        if (eski != null) for (File f : eski) f.delete();
        File f = new File(d, new File(ad).getName());
        try (FileOutputStream o = new FileOutputStream(f)) { o.write(veri); }
        return new Uri.Builder().scheme("content").authority(c.getPackageName() + ".paylas").appendPath(f.getName()).build();
    }

    private File bul(Uri u) throws FileNotFoundException {
        String ad = u.getLastPathSegment();
        File[] l = klasor(getContext()).listFiles();
        if (l != null) for (File f : l) if (f.getName().equals(ad)) return f;
        throw new FileNotFoundException();
    }

    @Override public boolean onCreate() { return true; }
    @Override public ParcelFileDescriptor openFile(Uri u, String mod) throws FileNotFoundException {
        return ParcelFileDescriptor.open(bul(u), ParcelFileDescriptor.MODE_READ_ONLY);
    }
    @Override public Cursor query(Uri u, String[] p, String s, String[] a, String o) {
        if (p == null) p = new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE};
        MatrixCursor c = new MatrixCursor(p);
        try {
            File f = bul(u);
            Object[] r = new Object[p.length];
            for (int i = 0; i < p.length; i++)
                r[i] = OpenableColumns.DISPLAY_NAME.equals(p[i]) ? f.getName() : OpenableColumns.SIZE.equals(p[i]) ? (Object) f.length() : null;
            c.addRow(r);
        } catch (FileNotFoundException e) { /* empty cursor */ }
        return c;
    }
    @Override public String getType(Uri u) { return String.valueOf(u).endsWith(".apk") ? "application/vnd.android.package-archive" : String.valueOf(u).endsWith(".pdf") ? "application/pdf" : "application/json"; }
    @Override public Uri insert(Uri u, ContentValues v) { throw new UnsupportedOperationException(); }
    @Override public int delete(Uri u, String s, String[] a) { throw new UnsupportedOperationException(); }
    @Override public int update(Uri u, ContentValues v, String s, String[] a) { throw new UnsupportedOperationException(); }
}
