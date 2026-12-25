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

package com.watabou.utils;

import com.badlogic.gdx.Files;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.GdxRuntimeException;
import com.watabou.noosa.Game;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;

public class FileUtils {
	
	// Helper methods for setting/using a default base path and file address mode
	
	private static Files.FileType defaultFileType = null;
	private static String defaultPath = "";
	
	public static void setDefaultFileProperties( Files.FileType type, String path ){
		defaultFileType = type;
		defaultPath = path;
	}
	
	public static FileHandle getFileHandle( String name ){
		return getFileHandle( defaultFileType, defaultPath, name );
	}
	
	public static FileHandle getFileHandle( Files.FileType type, String name ){
		return getFileHandle( type, "", name );
	}
	
	public static FileHandle getFileHandle( Files.FileType type, String basePath, String name ){
		switch (type){
			case Classpath:
				return Gdx.files.classpath( basePath + name );
			case Internal:
				return Gdx.files.internal( basePath + name );
			case External:
				return Gdx.files.external( basePath + name );
			case Absolute:
				return Gdx.files.absolute( basePath + name );
			case Local:
				return Gdx.files.local( basePath + name );
			default:
				return null;
		}
	}
	
	// Files

	//끝까지 쓴 임시 파일. 원래 파일과 바꾸다 끊기면 다음에 켤 때 되살린다
	private static final String TEMP = ".spdtmp";
	//쓰는 중인 임시 파일. 함께 저장하는 다른 파일은 아직 옛것이므로 되살리지 않고 버린다
	private static final String PART = ".spdpart";

	//looks to see if there is any evidence of interrupted saving
	public static boolean cleanTempFiles(){
		return cleanTempFiles("");
	}

	public static boolean cleanTempFiles( String dirName ){
		FileHandle dir = getFileHandle(dirName);
		boolean foundTemp = false;
		for (FileHandle file : dir.list()){
			if (file.isDirectory()){
				foundTemp = cleanTempFiles(dirName + file.name()) || foundTemp;
			} else if (file.length() == 0) {
				file.delete();
			} else {
				if (file.name().endsWith(PART)){
					file.delete();
					foundTemp = true;
				} else if (file.name().endsWith(TEMP)){
					FileHandle temp = file;
					FileHandle original = getFileHandle( defaultFileType, "", temp.path().replace(TEMP, "") );

					//replace the base file with the temp one if base is invalid or temp is valid and newer
					try {
						bundleFromStream(temp.read());

						try {
							bundleFromStream(original.read());

							if (temp.lastModified() > original.lastModified()) {
								temp.moveTo(original);
							} else {
								temp.delete();
							}

						} catch (Exception e) {
							temp.moveTo(original);
						}

					} catch (Exception e) {
						temp.delete();
					}

					foundTemp = true;
				}
			}
		}
		return foundTemp;
	}
	
	public static boolean fileExists( String name ){
		FileHandle file = getFileHandle( name );
		return file.exists() && !file.isDirectory() && file.length() > 0;
	}

	//returns length of a file in bytes, or 0 if file does not exist
	public static long fileLength( String name ){
		FileHandle file = getFileHandle( name );
		if (!file.exists() || file.isDirectory()){
			return 0;
		} else {
			return file.length();
		}
	}
	
	public static boolean deleteFile( String name ){
		return getFileHandle( name ).delete();
	}

	//replaces a file with junk data, for as many bytes as given
	//This is helpful as some cloud sync systems do not persist deleted, empty, or zeroed files
	public static void overwriteFile( String name, int bytes ){
		byte[] data = new byte[bytes];
		Arrays.fill(data, (byte)1);
		getFileHandle( name ).writeBytes(data, false);
	}
	
	// Directories
	
	public static boolean dirExists( String name ){
		FileHandle dir = getFileHandle( name );
		return dir.exists() && dir.isDirectory();
	}
	
	public static boolean deleteDir( String name ){
		FileHandle dir = getFileHandle( name );
		
		if (dir == null || !dir.isDirectory()){
			return false;
		} else {
			return dir.deleteDirectory();
		}
	}

	public static ArrayList<String> filesInDir( String name ){
		FileHandle dir = getFileHandle( name );
		ArrayList result = new ArrayList();
		if (dir != null && dir.isDirectory()){
			for (FileHandle file : dir.list()){
				result.add(file.name());
			}
		}
		return result;
	}
	
	// bundle reading
	
	//only works for base path
	public static synchronized Bundle bundleFromFile( String fileName ) throws IOException{
		try {
			FileHandle file = getFileHandle( fileName );
			if (!file.exists() || file.isDirectory() || file.length() == 0) {
				throw new IOException("file does not exist!");
			}
			return bundleFromStream(file.read());
		} catch (GdxRuntimeException e){
			//game classes expect an IO exception, so wrap the GDX exception in that
			throw new IOException(e);
		}
	}
	
	private static final String UNREADABLE = ".bad";

	//있는데 읽지 못해, 다음에 저장할 때 덮지 않고 따로 남길 파일
	private static final HashSet<String> unreadable = new HashSet<>();

	//판이 끝나도 남는 기록용. 읽지 못하면 부른 쪽은 빈 기록으로 시작하므로, 저장하면서 원래 파일을 잃지 않게 한다
	public static synchronized Bundle recordsFromFile( String fileName ) throws IOException{
		unreadable.remove( fileName );
		try {
			return bundleFromFile( fileName );
		} catch (IOException e){
			if (fileExists( fileName )) unreadable.add( fileName );
			throw e;
		}
	}

	//이미 남긴 것이 있으면 큰 쪽을 지킨다. 뒤에 깨진 것은 빈 기록에서 다시 쌓은 것이라 대개 더 적게 들어 있다
	private static void keepIfUnreadable( String fileName, FileHandle file ){
		if (!unreadable.remove( fileName )) return;
		FileHandle kept = getFileHandle( fileName + UNREADABLE );
		if (kept.exists() && kept.length() >= file.length()) return;
		try {
			kept.delete();
			file.moveTo( kept );
		} catch (GdxRuntimeException e){
			//남기지 못해도 새 기록은 저장해야 한다
			Game.reportException( e );
		}
	}

	private static Bundle bundleFromStream( InputStream input ) throws IOException{
		Bundle bundle = Bundle.read( input );
		input.close();
		return bundle;
	}
	
	// bundle writing
	
	//only works for base path
	public static void bundleToFile( String fileName, Bundle bundle ) throws IOException{
		bundlesToFiles( new String[]{ fileName }, new Bundle[]{ bundle } );
	}

	//서로 맞아야 하는 파일들. 하나라도 쓰지 못하면 모두 앞 저장 그대로 남긴다
	//턴 스레드가 저장하는 중에 앱을 내리면 그리는 스레드도 저장한다. 같은 임시 파일을 함께 쓰면 둘째가 첫째의 파일을 지운 뒤 옮길 것이 없어 파일이 사라진다
	//only works for base path
	public static synchronized void bundlesToFiles( String[] fileNames, Bundle[] bundles ) throws IOException{
		try {
			//write to temp files, then move them.
			// This helps prevent save corruption if writing is interrupted
			try {
				for (int i = 0; i < fileNames.length; i++){
					bundleToStream( getFileHandle( fileNames[i] + PART ).write( false ), bundles[i] );
				}
			} catch (IOException | GdxRuntimeException e){
				for (String name : fileNames) getFileHandle( name + PART ).delete();
				throw e;
			}
			for (String name : fileNames) replace( name + PART, name + TEMP );
			for (String name : fileNames){
				keepIfUnreadable( name, getFileHandle( name ) );
				replace( name + TEMP, name );
			}

		} catch (GdxRuntimeException e){
			//game classes expect an IO exception, so wrap the GDX exception in that
			throw new IOException(e);
		}
	}

	private static void replace( String from, String to ){
		FileHandle old = getFileHandle( to );
		if (old.exists()) old.delete();
		getFileHandle( from ).moveTo( old );
	}
	
	private static void bundleToStream( OutputStream output, Bundle bundle ) throws IOException{
		boolean written = Bundle.write( bundle, output );
		output.close();
		//저장 공간이 모자라면 잘린 파일이 남는다. 알리지 않으면 부른 쪽이 멀쩡한 파일을 그것으로 바꾼다
		if (!written) throw new IOException("could not write the whole file!");
	}

}
