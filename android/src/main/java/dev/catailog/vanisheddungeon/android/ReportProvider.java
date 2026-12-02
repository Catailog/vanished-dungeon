/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * Vanished Dungeon
 * Copyright (C) 2026 Catailog
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package dev.catailog.vanisheddungeon.android;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;

import java.io.File;
import java.io.FileNotFoundException;

//신고에 붙일 묶음 파일을 다른 앱이 읽게 한다. 게임 폴더의 zip 파일만, 읽기 권한을 받은 앱에게만 내준다
public class ReportProvider extends ContentProvider {

	private static final String TYPE = "zip";

	static Uri uri( Context context, File file ) {
		return new Uri.Builder().scheme( "content" ).authority( context.getPackageName() + ".reports" )
				.appendPath( file.getName() ).build();
	}

	private File file( Uri uri ) throws FileNotFoundException {
		String name = uri.getLastPathSegment();
		if (name == null || name.contains( "/" ) || !name.endsWith( "." + TYPE )) throw new FileNotFoundException();
		return new File( getContext().getFilesDir(), name );
	}

	@Override
	public boolean onCreate() {
		return true;
	}

	@Override
	public ParcelFileDescriptor openFile( Uri uri, String mode ) throws FileNotFoundException {
		return ParcelFileDescriptor.open( file( uri ), ParcelFileDescriptor.MODE_READ_ONLY );
	}

	@Override
	public Cursor query( Uri uri, String[] projection, String selection, String[] args, String order ) {
		try {
			File file = file( uri );
			MatrixCursor cursor = new MatrixCursor( new String[]{ OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE } );
			cursor.addRow( new Object[]{ file.getName(), file.length() } );
			return cursor;
		} catch (FileNotFoundException e) {
			return null;
		}
	}

	@Override
	public String getType( Uri uri ) {
		return "application/" + TYPE;
	}

	@Override
	public Uri insert( Uri uri, ContentValues values ) {
		return null;
	}

	@Override
	public int delete( Uri uri, String selection, String[] args ) {
		return 0;
	}

	@Override
	public int update( Uri uri, ContentValues values, String selection, String[] args ) {
		return 0;
	}
}
