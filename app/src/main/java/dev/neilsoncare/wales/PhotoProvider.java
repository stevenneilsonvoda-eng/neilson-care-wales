package dev.neilsoncare.wales;
import android.content.*;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.File;
import java.io.FileNotFoundException;
/** Serves app-private photo files to the camera app and share targets only, via granted URIs. Photos never enter the device gallery. */
public class PhotoProvider extends ContentProvider {
    File fileFor(Uri uri){ return new File(new File(getContext().getFilesDir(),"photos"), uri.getLastPathSegment()); }
    @Override public boolean onCreate(){ return true; }
    @Override public ParcelFileDescriptor openFile(Uri uri,String mode) throws FileNotFoundException {
        File f=fileFor(uri);
        int m = mode.contains("w") ? (ParcelFileDescriptor.MODE_WRITE_ONLY|ParcelFileDescriptor.MODE_CREATE|ParcelFileDescriptor.MODE_TRUNCATE) : ParcelFileDescriptor.MODE_READ_ONLY;
        return ParcelFileDescriptor.open(f,m);
    }
    @Override public String getType(Uri uri){ return "image/jpeg"; }
    @Override public Cursor query(Uri uri,String[] proj,String sel,String[] args,String sort){
        MatrixCursor c=new MatrixCursor(new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE});
        File f=fileFor(uri); c.addRow(new Object[]{f.getName(),f.length()}); return c;
    }
    @Override public Uri insert(Uri uri,ContentValues v){ throw new UnsupportedOperationException(); }
    @Override public int delete(Uri uri,String s,String[] a){ return fileFor(uri).delete()?1:0; }
    @Override public int update(Uri uri,ContentValues v,String s,String[] a){ throw new UnsupportedOperationException(); }
}
