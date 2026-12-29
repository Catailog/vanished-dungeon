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

package dev.catailog.vanisheddungeon.services.cloud;

import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;
import dev.catailog.vanisheddungeon.Badges;
import dev.catailog.vanisheddungeon.Legacy;
import dev.catailog.vanisheddungeon.VanishedDungeon;

import java.io.IOException;
import java.util.Arrays;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.UUID;

//이 기기가 어느 계정에 이어져 있고 그 총액에 무엇을 보탰는지. 두 파일에 나눠 둔다.
//- 유산 파일: 이어진 계정과 그동안 센 양. 오볼과 한 번에 저장되어야 세지 않은 오볼이나 두 번 센 오볼이 생기지 않는다
//- 기기 파일: 계정마다 이 기기의 번호와 마지막으로 안 총액. 유산 파일은 기기 백업으로 다른 휴대폰에 옮겨지므로
//  번호까지 거기 두면 두 기기가 같은 번호로 세게 된다
public final class ObolLink {

	private ObolLink() {}

	private static final class Counts {
		int earned;
		int hints;
		final TreeMap<String, Integer> rewards = new TreeMap<>();

		private static final String EARNED  = "earned";
		private static final String HINTS   = "hints";
		private static final String REWARDS = "rewards";

		void store( Bundle bundle ) {
			bundle.put( EARNED, earned );
			bundle.put( HINTS, hints );
			bundle.put( REWARDS, Profile.toBundleOf( rewards ) );
		}

		static Counts from( Bundle bundle ) {
			Counts result = new Counts();
			result.earned = bundle.getInt( EARNED );
			result.hints = bundle.getInt( HINTS );
			Profile.readInts( bundle, REWARDS, result.rewards );
			return result;
		}
	}

	private static final String LINK    = "account_link";
	private static final String ACCOUNT = "account";

	//이어진 적이 없으면 빈 글자. 연결을 끊어도 남아, 끊은 동안 번 것도 센다
	private static volatile String account = "";
	private static Counts counts = new Counts();

	public static void storeLegacy( Bundle bundle ) {
		if (account.isEmpty()) return;
		Bundle link = new Bundle();
		link.put( ACCOUNT, account );
		counts.store( link );
		bundle.put( LINK, link );
	}

	public static void restoreLegacy( Bundle bundle ) {
		Bundle link = bundle.contains( LINK ) ? bundle.getBundle( LINK ) : new Bundle();
		account = link.getString( ACCOUNT );
		counts = Counts.from( link );
		catchUp();
	}

	//유산 파일만 저장하지 못하고 꺼졌으면 센 양이 이미 올린 것보다 적다. 그대로 세면 다음에 번 것이 이미 올린 것에 묻힌다
	private static void catchUp() {
		if (account.isEmpty()) return;
		loadLinks();
		Link link = links.get( account );
		if (link == null) return;
		counts.earned = Math.max( counts.earned, sent( link.known.earned, link.id ) );
		counts.hints = Math.max( counts.hints, sent( link.known.hints, link.id ) );
	}

	private static int sent( Map<String, Integer> amounts, String id ) {
		Integer amount = amounts.get( id );
		return amount == null ? 0 : amount;
	}

	public static void onEarned( int amount ) {
		if (!account.isEmpty()) counts.earned += amount;
	}

	public static void onReward( String name, int amount ) {
		if (!account.isEmpty()) counts.rewards.put( name, amount );
	}

	public static void onHintBought( int price ) {
		if (!account.isEmpty()) counts.hints += price;
	}

	static String account() {
		Legacy.load();
		return account;
	}

	private static final String FILE    = "cloud.dat";
	private static final String DECLINED = "declined";
	private static final String SAVED_AT = "saved_at";
	private static final String LINKS   = "links";
	private static final String ID      = "id";
	private static final String KNOWN   = "known";
	private static final String LEFT    = "left";

	private static final class Link {
		final String id;
		//마지막으로 안 계정의 내역. 계정의 문서가 지워지거나 깨져도 총액이 줄지 않게 함께 올린다
		Obols known = new Obols();
		//다른 계정으로 옮겨 가기 전까지 센 양
		Counts left = new Counts();

		Link( String id ) {
			this.id = id;
		}
	}

	private static TreeMap<String, Link> links;
	//플레이어가 잇지 않기로 한 계정
	private static String declined;
	private static long savedAt;

	private static void loadLinks() {
		if (links != null) return;
		links = new TreeMap<>();
		declined = "";
		savedAt = 0;
		try {
			Bundle bundle = FileUtils.bundleFromFile( FILE );
			declined = bundle.getString( DECLINED );
			savedAt = bundle.getLong( SAVED_AT );
			Bundle all = bundle.getBundle( LINKS );
			for (String name : all.getKeys()) {
				Bundle b = all.getBundle( name );
				Link link = new Link( b.getString( ID ) );
				link.known = Obols.from( b.getBundle( KNOWN ) );
				link.left = Counts.from( b.getBundle( LEFT ) );
				links.put( name, link );
			}
		} catch (IOException e) {
			//이어진 적이 없는 기기
		}
	}

	private static void saveLinks() throws IOException {
		Bundle all = new Bundle();
		for (Map.Entry<String, Link> e : links.entrySet()) {
			Bundle b = new Bundle();
			b.put( ID, e.getValue().id );
			b.put( KNOWN, e.getValue().known.toBundle() );
			Bundle left = new Bundle();
			e.getValue().left.store( left );
			b.put( LEFT, left );
			all.put( e.getKey(), b );
		}
		Bundle bundle = new Bundle();
		bundle.put( DECLINED, declined );
		bundle.put( SAVED_AT, savedAt );
		bundle.put( LINKS, all );
		FileUtils.bundleToFile( FILE, bundle );
	}

	private static Link newLink() {
		return new Link( UUID.randomUUID().toString().substring( 0, 13 ) );
	}

	static int deviceTotal() {
		return Legacy.obols() + Legacy.spent();
	}

	//저절로 이으면 안 되는 때 플레이어에게 물을 것. 물을 것이 없으면 null
	static CloudLink.Question ask( String to, Obols cloud ) {
		if (linkedTo( to )) return null;
		String from = account();
		int account = cloud.total(), device = deviceTotal();
		CloudLink.Kind kind;
		if (from.isEmpty()) {
			if (account == 0 || device == 0 || account == device) return null;
			kind = CloudLink.Kind.FIRST;
		} else if (from.equals( to )) {
			//되살린 오볼은 계정의 총액으로 바뀌므로, 계정이 비어 있을 때도 말없이 0으로 만들지 않는다
			if (device == 0 || account == device) return null;
			kind = CloudLink.Kind.RESTORED;
		} else {
			kind = CloudLink.Kind.OTHER_ACCOUNT;
		}
		return new CloudLink.Question( kind, to, account, device, totalAfterLinking( to, cloud ) );
	}

	//이 계정과 이은 뒤의 총액. 아무것도 바꾸지 않는다
	static int totalAfterLinking( String to, Obols cloud ) {
		loadLinks();
		String from = account();
		if (from.isEmpty()) return Math.max( cloud.total(), deviceTotal() );
		Link link = links.get( to );
		return link == null ? cloud.total() : Obols.merge( cloud, contribution( link, from.equals( to ) ? counts : link.left ) ).total();
	}

	//이 기기를 계정에 잇는다. 이미 이어져 있으면 아무것도 하지 않는다.
	//두 파일을 쓰는 사이에 꺼져도 다음에 다시 부르면 바르게 이어지도록 경우마다 쓰는 차례가 정해져 있다
	static void link( String to, Obols cloud ) throws IOException {
		loadLinks();
		String from = account();
		if (from.equals( to ) && links.containsKey( to )) return;

		if (from.isEmpty()) {
			//처음 잇는 기기. 유산 파일에 계정이 적히기 전에는 올리지 않으므로, 그 전에 꺼지면 새 번호로 다시 만든다
			Link old = links.get( to ), link = newLink();
			link.known = old == null ? Obols.merge( cloud, new Obols() ) : Obols.merge( cloud, old.known );
			link.known.open( link.id, deviceTotal(), rewardsReceived() );
			links.put( to, link );
			saveLinks();
			start( to, new Counts() );
		} else if (from.equals( to )) {
			//기기 백업에서 되살린 유산 파일. 거기 적힌 양은 다른 기기가 센 것이라 먼저 버린 뒤 번호를 만든다
			start( to, new Counts() );
			links.put( to, newLink() );
			saveLinks();
		} else {
			Link previous = links.get( from );
			if (previous != null) previous.left = counts;
			saveLinks();
			Link link = links.get( to );
			start( to, link == null ? new Counts() : link.left );
			if (link == null) {
				links.put( to, newLink() );
				saveLinks();
			}
		}
	}

	private static void start( String to, Counts from ) {
		account = to;
		counts = from;
		Legacy.save();
	}

	private static TreeSet<String> rewardsReceived() {
		Bundle legacy = new Bundle();
		Legacy.store( legacy );
		TreeSet<String> rewards = new TreeSet<>();
		for (String boss : Profile.strings( legacy, ProfileStore.FIRST_KILLS )) rewards.add( Legacy.bossReward( boss ) );
		for (String hero : Profile.strings( legacy, ProfileStore.HEROES )) rewards.add( Legacy.heroPurchase( hero ) );
		if (Badges.isUnlocked( Badges.Badge.FIRST_CLEAR )) rewards.add( Legacy.FIRST_CLEAR );
		return rewards;
	}

	private static Obols contribution( Link link, Counts counted ) {
		Obols own = new Obols();
		own.earned.put( link.id, counted.earned );
		own.hints.put( link.id, counted.hints );
		own.rewards.putAll( counted.rewards );
		return Obols.merge( link.known, own );
	}

	//이 기기가 아는 계정의 내역에 이 기기가 센 것을 더한 것. 이어진 적이 없으면 비어 있다
	static Obols contribution() {
		loadLinks();
		Link link = links.get( account() );
		return link == null ? new Obols() : contribution( link, counts );
	}

	static void learn( Obols merged ) throws IOException {
		loadLinks();
		Link link = links.get( account() );
		if (link == null) return;
		link.known = merged;
		saveLinks();
	}

	static boolean linkedTo( String to ) {
		loadLinks();
		return account().equals( to ) && links.containsKey( to );
	}

	static boolean linked() {
		return linkedTo( account() );
	}

	static String declined() {
		loadLinks();
		return declined;
	}

	static void decline( String to ) throws IOException {
		loadLinks();
		if (declined.equals( to )) return;
		declined = to;
		saveLinks();
	}

	static long savedAt() {
		loadLinks();
		return savedAt;
	}

	static void savedAt( long time ) throws IOException {
		loadLinks();
		savedAt = time;
		saveLinks();
	}

	static boolean upToDate( Obols merged ) {
		loadLinks();
		return deviceTotal() == merged.total();
	}

	//이 기기의 총액을 계정 총액에 맞춘다. 이미 시작한 판의 유산은 그 판에 적혀 있어 바뀌지 않는다
	static void receive( Obols merged ) {
		if (upToDate( merged )) return;
		int total = merged.total();
		if (Legacy.spent() > total) Legacy.reset();
		Legacy.setObols( total - Legacy.spent() );
	}
}
