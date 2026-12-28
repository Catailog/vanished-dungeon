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

package dev.catailog.vanisheddungeon.extras;

import dev.catailog.vanisheddungeon.Chrome;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.effects.BlobEmitter;
import dev.catailog.vanisheddungeon.effects.terrain.CrowdCheerIcon;
import dev.catailog.vanisheddungeon.effects.terrain.CrowdDemons;
import dev.catailog.vanisheddungeon.effects.terrain.TerrainEffects;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.journal.VisitedDungeons;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.scenes.TitleScene;
import dev.catailog.vanisheddungeon.services.analytics.Analytics;
import dev.catailog.vanisheddungeon.services.analytics.AnalyticsService;
import dev.catailog.vanisheddungeon.services.analytics.RunLog;
import dev.catailog.vanisheddungeon.services.cloud.Cloud;
import dev.catailog.vanisheddungeon.services.cloud.CloudService;
import dev.catailog.vanisheddungeon.services.cloud.ObolLink;
import dev.catailog.vanisheddungeon.services.purchases.PurchaseService;
import dev.catailog.vanisheddungeon.services.purchases.Purchases;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import dev.catailog.vanisheddungeon.ui.CheckBox;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.ui.DungeonArea;
import dev.catailog.vanisheddungeon.ui.TitleDungeonBackground;
import dev.catailog.vanisheddungeon.windows.WndEffectLook;
import dev.catailog.vanisheddungeon.windows.WndTitleDungeon;
import dev.catailog.vanisheddungeon.windows.WndWindowBorder;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Bundle;
import com.watabou.utils.DeviceCompat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class Extras {

	private Extras() {}

	//빌드에 들어온 배포처별 결제 모듈(Play 결제, 처음부터 열림, 결제 없음)을 찾아 붙인다
	public static void init() {
		try {
			Class<?> impl = Class.forName( "dev.catailog.vanisheddungeon.services.purchases.PurchaseImpl" );
			Purchases.service = (PurchaseService) impl.getMethod( "getPurchaseService" ).invoke( null );
		} catch (ReflectiveOperationException e) {
			Purchases.service = null;
		}
		//디버그 빌드는 패키지 이름이 달라 계정에 연결할 수 없고, 시험하던 기록이 올라가서도 안 된다
		if (!DeviceCompat.isDebug()) {
			try {
				Class<?> impl = Class.forName( "dev.catailog.vanisheddungeon.services.cloud.CloudImpl" );
				Cloud.use( (CloudService) impl.getMethod( "getCloudService" ).invoke( null ) );
			} catch (ReflectiveOperationException e) {
				Cloud.use( null );
			}
			try {
				Class<?> impl = Class.forName( "dev.catailog.vanisheddungeon.services.analytics.AnalyticsImpl" );
				Analytics.use( (AnalyticsService) impl.getMethod( "getAnalyticsService" ).invoke( null ) );
			} catch (ReflectiveOperationException e) {
				Analytics.use( null );
			}
		}
	}

	public static List<String> messageFiles() {
		return Collections.singletonList( "messages/extras/extras" );
	}

	public static void onTitle() {
		if (Purchases.supportsPurchases()) Purchases.refresh( null );
		Cloud.sync();
		Analytics.watchResume();
	}

	//타이틀에 떠 있는 창이 없는 동안 프레임마다
	public static void onTitleIdle() {
		if (Analytics.asking()) VanishedDungeon.scene().addToFront( new WndAnalytics() );
		else if (Cloud.confirming()) VanishedDungeon.scene().addToFront( new WndCloud() );
	}

	public static void onLeaveGame() {
		Cloud.leave();
	}

	public static void onRunEnded() {
		Cloud.sync();
	}

	public static void onRunStarted() {
		RunLog.started();
	}

	public static void storeRun( Bundle bundle ) {
		RunLog.store( bundle );
	}

	public static void onRunSaved() {
		RunLog.saved();
	}

	public static void restoreRun( Bundle bundle ) {
		RunLog.restore( bundle );
	}

	public static void onRunRecorded( boolean win, Class<?> cause ) {
		RunLog.ended( win, cause );
	}

	public static void onRunErased( int slot ) {
		RunLog.erased( slot );
	}

	public static void onBossMet( Mob boss ) {
		RunLog.bossMet( boss );
	}

	public static void onMobDied( Mob mob ) {
		RunLog.mobDied( mob );
	}

	//싸움에서 졌지만 판은 이어질 때. 앙크나 유산, 임프 덕에 살아났거나 다시 싸울 수 없는 곳으로 떨어졌다
	public static void onHeroFell() {
		RunLog.heroFell();
	}

	public static void onItemUsed( Class<?> item, int uses ) {
		RunLog.itemUsed( item, uses );
	}

	public static void onItemUpgraded( Item item ) {
		RunLog.upgraded( item );
	}

	public static void onItemCrafted( Item item ) {
		RunLog.crafted( item );
	}

	public static void onLegacyClosed() {
		Cloud.sync();
	}

	public static void restoreLegacy( Bundle bundle ) {
		ObolLink.restoreLegacy( bundle );
	}

	public static void storeLegacy( Bundle bundle ) {
		ObolLink.storeLegacy( bundle );
	}

	public static void onObolsEarned( int amount ) {
		ObolLink.onEarned( amount );
	}

	public static void onRewardEarned( String name, int amount ) {
		ObolLink.onReward( name, amount );
	}

	public static void onHintBought( int price ) {
		ObolLink.onHintBought( price );
	}

	public static void restoreGlobal( Bundle bundle ) {
		VisitedDungeons.restore( bundle );
	}

	public static void storeGlobal( Bundle bundle ) {
		VisitedDungeons.store( bundle );
	}

	public static void onLevelEntered( Level level ) {
		VisitedDungeons.visit( level );
		Cloud.sync();
	}

	public static boolean hasStore() {
		return Purchases.supportsPurchases();
	}

	public static Class<? extends PixelScene> supportScene() {
		return StoreScene.class;
	}

	//설정에서 고른 던전. 훈장이 없거나 아직 들어가 보지 않았으면 기본 배경(null)
	public static DungeonArea chosenTitleDungeon() {
		if (!Purchases.ownsTitleDungeons()) return null;
		String name = ExtrasSettings.titleDungeon();
		for (DungeonArea d : DungeonArea.values()) {
			if (d.name().equals( name )) return d.visited() ? d : null;
		}
		return null;
	}

	public static Group titleBackground( int width, int height ) {
		DungeonArea dungeon = chosenTitleDungeon();
		return dungeon != null ? TitleDungeonBackground.create( dungeon, width, height ) : null;
	}

	public static String themed( String asset ) {
		return Borders.themed( asset, Borders.border() );
	}

	public static int[] borderColors() {
		return Borders.colors();
	}

	public static NinePatch chrome( Chrome.Type type ) {
		return Borders.chrome( type );
	}

	//설정 화면 탭에 더하는 줄. 테두리는 화면과 설정 창까지 모두 다시 만들어야 바뀌고, 다시 만들 때 설정 창은 같은 탭으로 다시 열린다.
	//연출은 창을 닫을 때 화면을 새로 만들므로 그때 붙거나 빠진다
	public static ArrayList<Component> displaySettings() {
		ArrayList<Component> rows = new ArrayList<>();

		if (Purchases.ownsBorders()) {
			rows.add( new RedButton( Messages.get( Extras.class, "border", WndWindowBorder.name( Borders.border() ) ) ) {
				@Override
				public void update() {
					super.update();
					MedalNews.flash( this, Purchases.TOKEN_BORDERS );
				}

				@Override
				protected void onClick() {
					MedalNews.press( this, Purchases.TOKEN_BORDERS );
					VanishedDungeon.scene().addToFront( new WndWindowBorder( () -> VanishedDungeon.seamlessResetScene() ) );
				}
			} );
		}

		if (Purchases.ownsCosmeticEffects()) {
			CheckBox chkEffects = new CheckBox( Messages.get( Extras.class, "cosmetic_effects" ) ) {
				@Override
				public void update() {
					super.update();
					MedalNews.flash( this, Purchases.TOKEN_EFFECTS );
				}

				@Override
				protected void onClick() {
					super.onClick();
					MedalNews.press( this, Purchases.TOKEN_EFFECTS );
					ExtrasSettings.cosmeticEffectsOn( checked() );
				}
			};
			chkEffects.checked( ExtrasSettings.cosmeticEffectsOn() );
			rows.add( chkEffects );

			rows.add( new RedButton( effectLookLabel() ) {
				@Override
				public void update() {
					super.update();
					MedalNews.flash( this, MedalNews.EFFECT_LOOK );
				}

				@Override
				protected void onClick() {
					MedalNews.press( this, MedalNews.EFFECT_LOOK );
					VanishedDungeon.scene().addToFront( new WndEffectLook( () -> text( effectLookLabel() ) ) );
				}
			} );
		}

		if (Purchases.ownsTitleDungeons()) {
			rows.add( new RedButton( titleDungeonLabel() ) {
				@Override
				public void update() {
					super.update();
					MedalNews.flash( this, Purchases.TOKEN_TITLE );
				}

				@Override
				protected void onClick() {
					MedalNews.press( this, Purchases.TOKEN_TITLE );
					VanishedDungeon.scene().addToFront( new WndTitleDungeon( () -> {
						if (VanishedDungeon.scene() instanceof TitleScene) {
							VanishedDungeon.seamlessResetScene();
						} else {
							text( titleDungeonLabel() );
						}
					} ) );
				}
			} );
		}

		return rows;
	}

	public static ArrayList<Component> connectionSettings() {
		ArrayList<Component> rows = new ArrayList<>();
		if (Cloud.supported()) {
			rows.add( new RedButton( Messages.get( Extras.class, "cloud" ) ) {
				@Override
				protected void onClick() {
					VanishedDungeon.scene().addToFront( new WndCloud() );
				}
			} );
		}
		if (Analytics.supported()) {
			rows.add( new RedButton( Messages.get( Extras.class, Analytics.on() ? "analytics_on" : "analytics_off" ) ) {
				@Override
				protected void onClick() {
					VanishedDungeon.scene().addToFront( new WndAnalytics( () ->
							text( Messages.get( Extras.class, Analytics.on() ? "analytics_on" : "analytics_off" ) ) ) );
				}
			} );
		}
		return rows;
	}

	public static boolean newDisplaySettings() {
		return MedalNews.tabUnseen();
	}

	public static void displayTabSeen() {
		MedalNews.seeTab();
	}

	public static void settingsClosed() {
		MedalNews.closeSettings();
	}

	public static int newSettingColor() {
		return MedalNews.flashColor();
	}

	private static String effectLookLabel() {
		return Messages.get( Extras.class, "effect_look", WndEffectLook.name( ExtrasSettings.newEffects() ) );
	}

	private static String titleDungeonLabel() {
		DungeonArea d = chosenTitleDungeon();
		return Messages.get( Extras.class, "title_dungeon", d != null ? d.title() : Messages.get( WndTitleDungeon.class, "default" ) );
	}

	//신버전은 꾸미기 효과를 산 사람이 골랐을 때만 나온다
	public static boolean classicEffects() {
		return !Purchases.ownsCosmeticEffects() || !ExtrasSettings.newEffects();
	}

	public static boolean dungeonEffects() {
		return !VanishedDungeon.plainVisuals && Purchases.cosmeticEffects();
	}

	public static Group terrainLayer( boolean raised ) {
		return new TerrainEffects( raised ? TerrainEffects.Layer.RAISED : TerrainEffects.Layer.FLOOR );
	}

	//솟은 연출 가운데 장애물의 것과 벽의 것
	public static Group obstacleTerrainLayer() {
		return new TerrainEffects( TerrainEffects.Layer.RAISED_OBSTACLES );
	}

	public static Group wallTerrainLayer() {
		return new TerrainEffects( TerrainEffects.Layer.RAISED_WALLS );
	}

	public static void terrainSource( DungeonTilemap tiles, DungeonTilemap walls ) {
		TerrainEffects.readFrom( tiles, walls );
	}

	public static void decorate( Level level, Group visuals ) {
		if (dungeonEffects()) LevelDecor.decorate( level, visuals );
	}

	public static void decorateWalls( Level level, Group walls ) {
		if (dungeonEffects()) LevelDecor.decorateWalls( level, walls );
	}

	public static void refreshVisuals( Level level, Group visuals, int cell ) {
		if (dungeonEffects()) LevelDecor.refreshVisuals( level, visuals, cell );
	}

	//던전 연출이 켜져 있으면 솥 수면에서 오르는 거품이 따로 있다
	public static void alchemyBubbles( BlobEmitter emitter ) {
		if (!dungeonEffects()) {
			emitter.start( Speck.factory( Speck.BUBBLE ), 0.33f, 0 );
		}
	}

	//새 소식 줄 아이콘의 던전 연출(연금솥 거품, 관중 환호). 던전에서 연출이 보일 때만 움직이고 아니면 멈춘 그림이다
	public static Image changeIconEffect( Image icon, String effect ) {
		if (!dungeonEffects()) return icon;
		switch (effect) {
			case "alchemy": return new ChangeIconFx( icon );
			case "cheer": return new CrowdCheerIcon( icon );
			default: return icon;
		}
	}

	public static void crowdCheer() {
		CrowdDemons.cheer();
	}

	public static void crowdCheer( float seconds ) {
		CrowdDemons.cheer( seconds );
	}
}
