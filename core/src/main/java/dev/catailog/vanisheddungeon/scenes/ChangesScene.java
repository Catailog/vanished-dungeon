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

package dev.catailog.vanisheddungeon.scenes;

import dev.catailog.vanisheddungeon.ui.Window;
import dev.catailog.vanisheddungeon.windows.WndTitledMessage;
import dev.catailog.vanisheddungeon.TestMode;
import dev.catailog.vanisheddungeon.VDSettings;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.BusyIndicator;
import dev.catailog.vanisheddungeon.ui.Dropdown;
import dev.catailog.vanisheddungeon.ui.ExitButton;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.ui.ScrollPane;
import dev.catailog.vanisheddungeon.ui.TitleBackground;
import dev.catailog.vanisheddungeon.ui.changelist.ChangeLog;
import dev.catailog.vanisheddungeon.ui.changelist.ChangeRow;
import dev.catailog.vanisheddungeon.windows.PaddedScroll;
import dev.catailog.vanisheddungeon.windows.IconTitle;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.RectF;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class ChangesScene extends PixelScene {

	//판을 새 판부터 위에 늘어놓는지
	private static final boolean NEWEST_FIRST = true;
	//한 판 안의 줄을 갈래끼리 묶어 아래 순서로 늘어놓는지. 아니면 기록에 적은 순서
	private static final boolean GROUP_BY_KIND = true;
	private static final List<ChangeLog.Kind> KIND_ORDER = Arrays.asList(
			ChangeLog.Kind.NEW, ChangeLog.Kind.BUFF, ChangeLog.Kind.NERF, ChangeLog.Kind.FIX, ChangeLog.Kind.TWEAK );

	private static final int MAX_WIDTH = 240;
	private static final int GAP = 4;
	private static final int NOTICE_COLOR = 0xAAAAAA;
	//한글 글자는 줄 높이보다 조금 위로 그려진다. 목록 맨 윗줄이 스크롤 칸 윗변에 잘리지 않게 띄운다
	private static final int LIST_TOP_ROOM = 2;

	//데스크탑에서 창 크기가 바뀌면 장면을 통째로 새로 만든다. 그때 고른 판, 스크롤, 열린 창을 이어 가도록 남겨 둔다.
	//타이틀에서 새로 들어올 때는 enter()가 지워 기본값으로 시작한다
	private static class State {
		//번호들이 가리키는 목록. 화면이 바뀌는 사이에 새로 받았으면 지금 내역과 다를 수 있다
		List<ChangeLog.Version> versions;
		int since;
		int until;
		float scroll;
		//펼쳐 둔 드롭다운 목록: 0 없음, 1 왼쪽, 2 오른쪽
		int openList;
		ChangeLog.Change openChange;
		int base;
		boolean warned;
	}
	private static State saved;

	public static void enter(){
		saved = null;
		VanishedDungeon.switchNoFade( ChangesScene.class );
	}

	private List<ChangeLog.Version> versions;
	private Dropdown from;
	private Dropdown to;
	private RenderedTextBlock offline;
	private boolean fetching = true;
	private ScrollPane list;
	private final List<ChangeRow> rows = new ArrayList<>();
	private float listWidth;
	private float bottom;
	//왼쪽 기본값을 정하는 판. 들어올 때 한 번 정해, 이번에 본 판으로 바뀐 저장값에 흔들리지 않게 한다
	private int base;
	private boolean warned;

	@Override
	public void create() {
		super.create();

		int w = Camera.main.width;
		int h = Camera.main.height;
		RectF insets = getCommonInsets();

		add( new TitleBackground( w, h ) );
		add( new ColorBlock( w, h, 0x44000000 ) );

		listWidth = Math.min( w - insets.left - insets.right - 2 * GAP, MAX_WIDTH );
		float left = insets.left + (w - insets.left - insets.right - listWidth) / 2f;

		//다른 화면처럼 맨 위 띠에 제목과 나가기 단추만 두고, 드롭다운은 그 띠 아래에서 시작한다
		ExitButton btnExit = new ExitButton();
		btnExit.setPos( w - btnExit.width() - insets.right, insets.top );

		IconTitle title = new IconTitle( Icons.get( Icons.CHANGES ), Messages.get( this, "title" ) );
		title.setSize( listWidth, 0 );
		title.setPos( left + (listWidth - title.reqWidth()) / 2f, insets.top + (btnExit.height() - title.height()) / 2f );
		align( title );
		add( title );

		State state = saved;
		saved = null;
		versions = state != null ? state.versions : ChangeLog.versions();
		base = state != null ? state.base : seenBase();
		warned = state != null && state.warned;
		from = new Dropdown( names( versions ), state != null ? state.since : defaultSince( versions ) ){
			@Override
			protected void onChange( int index ) {
				keepSpan( true, true );
				refresh();
			}
		};
		to = new Dropdown( names( versions ), state != null ? state.until : newest( versions ) ){
			@Override
			protected void onChange( int index ) {
				keepSpan( false, true );
				refresh();
			}
		};
		from.lastFirst( NEWEST_FIRST );
		to.lastFirst( NEWEST_FIRST );
		float half = (listWidth - GAP) / 2f;
		from.setRect( left, btnExit.bottom() + GAP, half, 16 );
		to.setRect( left + half + GAP, from.top(), half, 16 );
		add( from );
		add( to );

		list = new PaddedScroll( new Component() );
		add( list );
		bottom = h - insets.bottom;
		layoutList();

		refresh();

		BusyIndicator spinner = new BusyIndicator(){
			@Override
			protected boolean busy() {
				return fetching;
			}
		};
		spinner.hardlight( NOTICE_COLOR );
		if (versions.isEmpty()){
			spinner.x = list.left() + (list.width() - spinner.width()) / 2f;
			spinner.y = list.top() + (list.height() - spinner.height()) / 2f;
		} else {
			spinner.x = title.left() + title.reqWidth() + GAP;
			spinner.y = title.centerY() - spinner.height() / 2f;
		}
		align( spinner );
		add( spinner );

		add( btnExit );

		if (state != null){
			list.scrollTo( 0, state.scroll );
			if (state.openList == 1) from.open();
			if (state.openList == 2) to.open();
			if (state.openChange != null) addToFront( new ChangeRow.Detail( state.openChange ) );
		}

		markSeen();
		if (state == null) warnIfFar();

		ChangeLog.fetch( ok -> {
			fetching = false;
			if (VanishedDungeon.scene() != this) return;
			if (ok) showReceived();
			else showOffline();
		});
	}

	@Override
	public void destroy() {
		if (from == null || list == null){
			super.destroy();
			return;
		}
		State state = new State();
		state.versions = versions;
		state.since = from.selected();
		state.until = to.selected();
		state.scroll = list.content().camera.scroll.y;
		state.openList = from.isOpen() ? 1 : (to.isOpen() ? 2 : 0);
		state.base = base;
		state.warned = warned;
		for (Gizmo g : members.toArray( new Gizmo[0] )){
			if (g instanceof ChangeRow.Detail) state.openChange = ((ChangeRow.Detail) g).change;
		}
		saved = state;
		super.destroy();
	}

	private static String[] names( List<ChangeLog.Version> versions ){
		String[] names = new String[versions.size()];
		for (int i = 0; i < names.length; i++){
			names[i] = ChangeLog.label( versions.get( i ) );
		}
		return names;
	}

	private int defaultSince( List<ChangeLog.Version> versions ){
		return ChangeLog.defaultSince( versions, base );
	}

	private static int seenBase(){
		int seen = VDSettings.newsSeen();
		return seen > 0 ? seen : TestMode.installedVersionCode();
	}

	private void markSeen(){
		if (versions.isEmpty()) return;
		int newest = versions.get( versions.size() - 1 ).code;
		if (newest > VDSettings.newsSeen()) VDSettings.newsSeen( newest );
	}

	//지난번에 본 판 뒤로 판이 한도보다 많이 나와 최근 판만 보여 줄 때 한 번 알린다
	private void warnIfFar(){
		if (warned || versions.isEmpty() || from.selected() != defaultSince( versions )) return;
		int skipped = ChangeLog.skipped( versions, base );
		if (skipped == 0) return;
		warned = true;
		String since = ChangeLog.label( versions.get( ChangeLog.unclampedSince( versions, base ) ) );
		addToFront( new WndTitledMessage( Icons.get( Icons.WARNING ), Messages.get( this, "far_title" ),
				Messages.get( this, "far_body", since, skipped, ChangeLog.MAX_SPAN ) ) );
	}

	private static int newest( List<ChangeLog.Version> versions ){
		return Math.max( 0, versions.size() - 1 );
	}

	//내역이 없으면 고를 판도 없어 드롭다운을 감추고 그 자리부터 목록을 둔다
	private void layoutList(){
		boolean empty = versions.isEmpty();
		from.visible = from.active = to.visible = to.active = !empty;
		float listTop = empty ? from.top() : (offline != null ? offline.bottom() : from.bottom()) + GAP;
		list.setRect( from.left(), listTop, listWidth, bottom - listTop );
	}

	//오른쪽이 가장 새 판이었으면 받은 가장 새 판으로 옮기고, 왼쪽도 처음 값 그대로였으면 새 처음 값으로 옮긴다.
	//사람이 고른 판은 받은 목록에서 같은 판을 찾는다
	private void showReceived(){
		List<ChangeLog.Version> received = ChangeLog.versions();
		if (received == versions) return;
		int oldSince = code( from.selected() ), oldUntil = code( to.selected() );
		boolean toNewest = to.selected() == newest( versions );
		boolean fromDefault = toNewest && from.selected() == defaultSince( versions );
		float scroll = list.content().camera.scroll.y;

		versions = received;
		String[] names = names( received );
		from.options( names, fromDefault ? defaultSince( received ) : indexOf( oldSince ) );
		to.options( names, toNewest ? newest( received ) : indexOf( oldUntil ) );
		keepSpan( false, false );
		layoutList();
		refresh();
		markSeen();
		if (fromDefault) warnIfFar();
		if (code( from.selected() ) == oldSince && code( to.selected() ) == oldUntil) list.scrollTo( 0, scroll );
	}

	private int code( int index ){
		return index < versions.size() ? versions.get( index ).code : 0;
	}

	//그 판이 목록에서 사라졌으면 그보다 옛 판 가운데 가장 새 판
	private int indexOf( int code ){
		int index = 0;
		for (int i = 0; i < versions.size(); i++){
			if (versions.get( i ).code <= code) index = i;
		}
		return index;
	}

	//두 판이 한도보다 멀면 방금 고르지 않은 쪽을 따라 옮긴다. 사람이 고른 탓이면 그렇게 맞췄다고 알린다
	private void keepSpan( boolean movedSince, boolean tell ){
		int[] fixed = ChangeLog.clampSpan( from.selected(), to.selected(), movedSince );
		if (fixed == null) return;
		from.options( from.options(), fixed[0] );
		to.options( to.options(), fixed[1] );
		if (tell) addToFront( spanClampedWindow() );
	}

	private void showOffline(){
		if (versions.isEmpty()){
			refresh();
			return;
		}
		offline = PixelScene.renderTextBlock( Messages.get( this, "offline" ), 6 );
		offline.hardlight( NOTICE_COLOR );
		offline.maxWidth( (int) listWidth );
		offline.setPos( from.left(), from.bottom() + GAP );
		align( offline );
		add( offline );
		layoutList();
	}

	//왼쪽 판 다음부터 오른쪽 판까지 판마다 따로 보여 준다. 같은 수치가 두 번 바뀌어도 합치지 않는다
	private void refresh() {
		Component content = list.content();
		//clear는 줄을 떼기만 해, 없애지 않으면 떼어 낸 줄도 누름을 계속 받는다
		for (ChangeRow row : rows) {
			row.killAndErase();
			row.destroy();
		}
		rows.clear();
		content.clear();

		int since = code( from.selected() );
		int until = code( to.selected() );

		float y = LIST_TOP_ROOM;
		if (versions.isEmpty()) {
			if (!fetching) y = addNote( content, Messages.get( this, "offline_empty" ), y );
		} else if (since > until) {
			y = addNote( content, Messages.get( this, "wrong_order" ), y );
		} else {
			boolean any = false;
			for (int i = 0; i < versions.size(); i++){
				ChangeLog.Version v = versions.get( NEWEST_FIRST ? versions.size() - 1 - i : i );
				if (v.code <= since || v.code > until) continue;
				any = true;

				RenderedTextBlock header = PixelScene.renderTextBlock( "_" + ChangeLog.label( v ) + "  " + v.date + "_", 8 );
				header.setPos( 0, y );
				content.add( header );
				y = header.bottom() + 2;

				ColorBlock line = new ColorBlock( listWidth, 1, 0xFF333333 );
				line.y = y;
				content.add( line );
				y += 1 + GAP;

				List<ChangeLog.Change> changes = new ArrayList<>( v.changes );
				if (GROUP_BY_KIND) changes.sort( Comparator.comparingInt( c -> KIND_ORDER.indexOf( c.kind ) ) );
				for (ChangeLog.Change c : changes){
					ChangeRow row = new ChangeRow( c );
					row.setRect( 0, y, listWidth, 0 );
					content.add( row );
					rows.add( row );
					y = row.bottom() + 2;
				}
				if (v.changes.isEmpty()) {
					y = addNote( content, Messages.get( this, "empty" ), y );
				}
				y += GAP * 2;
			}
			if (!any) {
				y = addNote( content, Messages.get( this, "none" ), y );
			}
		}

		content.setSize( listWidth, y );
		list.setSize( list.width(), list.height() );
		list.scrollTo( 0, 0 );
	}

	private float addNote( Component content, String text, float y ){
		RenderedTextBlock note = PixelScene.renderTextBlock( text, 7 );
		note.maxWidth( (int) listWidth );
		note.setPos( 0, y );
		content.add( note );
		return note.bottom() + GAP;
	}

	@Override
	protected void onBackPressed() {
		VanishedDungeon.switchScene( TitleScene.class );
	}

	public static Window spanClampedWindow(){
		return new WndTitledMessage( Icons.get( Icons.WARNING ), Messages.get( ChangesScene.class, "span_title" ),
				Messages.get( ChangesScene.class, "span_clamped", ChangeLog.MAX_SPAN ) );
	}
}
