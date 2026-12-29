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

import dev.catailog.vanisheddungeon.Chrome;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.GamesInProgress;
import dev.catailog.vanisheddungeon.GhostMode;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.AscensionChallenge;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.hero.GamblerTalents;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.GorgonMerchant;
import dev.catailog.vanisheddungeon.actors.mobs.Aion;
import dev.catailog.vanisheddungeon.actors.mobs.Iason;
import dev.catailog.vanisheddungeon.actors.mobs.Moirai;
import dev.catailog.vanisheddungeon.actors.mobs.Pandora;
import dev.catailog.vanisheddungeon.actors.mobs.Pangaion;
import dev.catailog.vanisheddungeon.actors.mobs.Sisyphus;
import dev.catailog.vanisheddungeon.actors.mobs.Smintheus;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.effects.ShadowBox;
import dev.catailog.vanisheddungeon.extras.Extras;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.LostBackpack;
import dev.catailog.vanisheddungeon.journal.Document;
import dev.catailog.vanisheddungeon.journal.Notes;
import dev.catailog.vanisheddungeon.items.quest.EscapeCrystal;
import dev.catailog.vanisheddungeon.items.quest.ThracianPickaxe;
import dev.catailog.vanisheddungeon.items.trinkets.ThreadOfRegret;
import dev.catailog.vanisheddungeon.items.wands.WandOfLivingEarth;
import dev.catailog.vanisheddungeon.levels.IasonLevel;
import dev.catailog.vanisheddungeon.levels.AionLevel;
import dev.catailog.vanisheddungeon.levels.MoiraiLevel;
import dev.catailog.vanisheddungeon.levels.PandoraLevel;
import dev.catailog.vanisheddungeon.levels.PangaionLevel;
import dev.catailog.vanisheddungeon.levels.SisyphusLevel;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.LevelGenAbortedException;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.features.Chasm;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.rooms.special.SpecialRoom;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.DungeonArea;
import dev.catailog.vanisheddungeon.ui.GameLog;
import dev.catailog.vanisheddungeon.ui.IconButton;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.TitleBackground;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.ui.StyledButton;
import dev.catailog.vanisheddungeon.utils.CrashLog;
import dev.catailog.vanisheddungeon.windows.WndError;
import dev.catailog.vanisheddungeon.windows.WndLevelGenFailed;
import com.watabou.gltextures.TextureCache;
import com.watabou.input.KeyEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.tweeners.Tweener;
import com.watabou.utils.BArray;
import com.watabou.utils.Callback;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.FileUtils;
import com.watabou.utils.GameMath;
import com.watabou.utils.PlatformSupport;
import com.watabou.utils.Random;
import com.watabou.utils.RectF;
import com.watabou.utils.Signal;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;

public class InterlevelScene extends PixelScene {
	
	//slow fade on entering a new region
	private static final float SLOW_FADE = 1f; //.33 in, 1.33 steady, .33 out, 2 seconds total
	//norm fade when loading, falling, returning, or descending to a new floor
	private static final float NORM_FADE = 0.67f; //.33 in, .67 steady, .33 out, 1.33 seconds total
	//fast fade when ascending, or descending to a floor you've been on
	private static final float FAST_FADE = 0.50f; //.33 in, .33 steady, .33 out, 1 second total
	
	private static float fadeTime;
	
	public enum Mode {
		DESCEND, ASCEND, CONTINUE, RESURRECT, RETURN, FALL, RESET, GHOST, NONE
	}
	public static Mode mode;

	public static LevelTransition curTransition = null;
	public static int returnDepth;
	public static int returnBranch;
	public static int returnPos;
	//가짜 사망진단서로 잠긴 층을 떠날 때. 다시 오면 보스전을 처음부터 하도록 떠나는 층을 새로 지어 둔다
	public static boolean resetLeftLevel = false;
	//가짜 사망진단서로 숨겨진 보스의 싸움터를 떠나거나 이아손과 싸우다 떨어질 때. 다시 갈 수 없는 곳이라 바닥의 아이템을 도착한 칸으로 옮긴다
	public static boolean bringFloorItems = false;

	public static boolean fallIntoPit;
	
	private enum Phase {
		FADE_IN, STATIC, FADE_OUT
	}
	private Phase phase;
	private float timeLeft;

	public Image background;

	private RenderedTextBlock loadingText;

	private RenderedTextBlock storyMessage;
	private ShadowBox storyBG;
	private StyledButton btnContinue;
	private IconButton btnHideStory;
	
	private static Thread thread;
	private static Exception error = null;
	private boolean errorShown = false;
	private float waitingTime;

	public static int lastRegion = -1;

	//층을 다 지으면 처음 온 지역인지 알 수 없어, 옮기기 시작할 때 정해 둔다. 읽는 중이 아니면 null
	private static String introPage;
	private Signal.Listener<KeyEvent> storyKeys;

	private RectF insets;

	{
		inGameScene = true;
	}
	
	@Override
	public void create() {
		super.create();
		
		String loadingAsset;
		int loadingDepth;
		fadeTime = NORM_FADE;

		long seed = Dungeon.seed;
		switch (mode){
			default:
				loadingDepth = Dungeon.depth;
				break;
			case CONTINUE:
				loadingDepth = GamesInProgress.check(GamesInProgress.curSlot).depth;
				seed = GamesInProgress.check(GamesInProgress.curSlot).seed;
				break;
			case DESCEND:
				if (Dungeon.hero == null){
					loadingDepth = 1;
					fadeTime = SLOW_FADE;
				} else {
					if (curTransition != null)  loadingDepth = curTransition.destDepth;
					else                        loadingDepth = Dungeon.depth;
					if (Statistics.deepestFloor >= loadingDepth) {
						fadeTime = FAST_FADE;
					} else if (loadingDepth == 6 || loadingDepth == 11
							|| loadingDepth == 16 || loadingDepth == 21 || loadingDepth == 26) {
						fadeTime = SLOW_FADE;
					}
				}
				break;
			case FALL:
				//not accurate, but you can't ever fall into a new region
				loadingDepth = Dungeon.depth;
				break;
			case ASCEND:
				fadeTime = FAST_FADE;
				if (curTransition != null)  loadingDepth = curTransition.destDepth;
				else                        loadingDepth = Dungeon.depth;
				break;
			case RETURN:
				loadingDepth = returnDepth;
				break;
			case GHOST:
				fadeTime = FAST_FADE;
				loadingDepth = GhostMode.destDepth();
				break;
		}

		//flush the texture cache whenever moving between regions, helps reduce memory load
		int region = (int)Math.ceil(Dungeon.regionDepth(loadingDepth) / 5f);
		if (region != lastRegion){
			TextureCache.clear();
			TitleBackground.reset();
			lastRegion = region;
		}

		DungeonArea area = mode == Mode.CONTINUE ? GamesInProgress.check(GamesInProgress.curSlot).area : null;
		if (area == null) area = DungeonArea.at(Dungeon.regionDepth(loadingDepth));
		if (thread == null) {
			boolean newRegion = Dungeon.hero == null || (loadingDepth > Statistics.deepestFloor && loadingDepth % 5 == 1);
			introPage = mode == Mode.DESCEND && lastRegion <= 5 && newRegion ? area.introPage : null;
		}

		int loadingCenter = 400;

		//for portrait users, each run the splashes change what details they focus on
		Random.pushGenerator(seed+lastRegion);
			switch (lastRegion){
				case 1:
					switch (Random.Int(2)){
						case 0: loadingCenter = 180; break; //focus on rats and left side
						case 1: loadingCenter = 485; break; //focus on center pipe and door
					}
					break;
				case 2:
					switch (Random.Int(3)){
						case 0: loadingCenter = 190; break; //focus on left skeleton
						case 1: loadingCenter = 402; break; //focus on center arch
					}
					break;
				case 3:
					switch (Random.Int(3)){
						case 0: loadingCenter = 340; break; //focus on center gnoll groups
						case 1: loadingCenter = 625; break; //focus on right gnoll
					}
					break;
				case 4:
					switch (Random.Int(3)){
						case 0: loadingCenter = 275; break; //focus on left bookcases
						case 1: loadingCenter = 485; break; //focus on center pathway
					}
					break;
				case 5: default:
					switch (Random.Int(3)){
						case 0: loadingCenter = 145; break; //focus on left arches
						case 1: loadingCenter = 400; break; //focus on ripper demon
					}
					break;
			}
		Random.popGenerator();
		loadingAsset = area.splash;
		
		if (DeviceCompat.isDebug()){
			fadeTime = 0f;
		}

		insets = Game.platform.getSafeInsets(PlatformSupport.INSET_BLK).scale(1f/defaultZoom);

		int w = (int)(Camera.main.width - insets.left - insets.right);
		int h = (int)(Camera.main.height - insets.top - insets.bottom);

		background = new Image(loadingAsset);
		background.scale.set(Camera.main.height/background.height);

		if (Camera.main.width >= background.width()){
			background.x = (Camera.main.width - background.width())/2f;
		} else {
			background.x = Camera.main.width/2f - loadingCenter*background.scale.x;
			background.x = GameMath.gate(Camera.main.width - background.width(), background.x, 0);
		}
		background.y = (Camera.main.height - background.height())/2f;
		PixelScene.align(background);
		add(background);

		Image fadeLeft, fadeRight;
		fadeLeft = new Image(TextureCache.createGradient(0xFF000000, 0xFF000000, 0x00000000));
		fadeLeft.x = background.x-2;
		fadeLeft.scale.set(3, background.height());
		fadeLeft.visible = background.x > 0;
		add(fadeLeft);

		fadeRight = new Image(fadeLeft);
		fadeRight.x = background.x + background.width() + 2;
		fadeRight.y = background.y + background.height();
		fadeRight.angle = 180;
		fadeRight.visible = fadeLeft.visible;
		add(fadeRight);

		Image im = new Image(TextureCache.createGradient(0x00000000, 0x00000000, 0x00000000, 0x00000000, 0x00000000, 0xFF000000)){
			@Override
			public void update() {
				super.update();
				if (lastRegion == 6)                aa = 1;
				else if (phase == Phase.FADE_IN)    aa = Math.max( 0, 2*(timeLeft - (fadeTime - 0.333f)));
				else if (phase == Phase.FADE_OUT)   aa = Math.max( 0, 2*(0.333f - timeLeft));
				//else                                aa = 0;
			}
		};
		im.angle = 90;
		im.x = insets.left + w;
		im.scale.x = h/5f;
		im.scale.y = w;
		add(im);

		String text = Messages.get(Mode.class, mode.name());
		
		loadingText = PixelScene.renderTextBlock( text, 9 );
		loadingText.setPos(
				insets.left + w - loadingText.width() - 12,
				insets.top + h - loadingText.height() - 6
		);
		align(loadingText);
		add(loadingText);

		if (introPage != null){
			storyMessage = PixelScene.renderTextBlock(Document.INTROS.pageBody(introPage), 6);
			storyMessage.maxWidth( PixelScene.landscape() ? 180 : 125);
			storyMessage.setPos(insets.left+(w-storyMessage.width())/2f, insets.top+(h-storyMessage.height())/2f);

			storyBG = new ShadowBox();
			storyBG.boxRect(storyMessage.left()-10, storyMessage.top()-10, storyMessage.width()+20, storyMessage.height()+20);
			storyBG.alpha(0.8f);
			add(storyBG);
			add(storyMessage);

			btnContinue = new StyledButton(Chrome.Type.GREY_BUTTON_TR, Messages.get(InterlevelScene.class, "continue"), 9){
				@Override
				protected void onClick() {
					finishStory();
				}
			};
			btnContinue.icon(Icons.STAIRS.get());
			btnContinue.setSize(btnContinue.reqWidth()+10, 22);
			btnContinue.visible = false;
			btnContinue.enable(false);

			storyKeys = new Signal.Listener<KeyEvent>() {
				@Override
				public boolean onSignal(KeyEvent keyEvent) {
					if (!keyEvent.pressed && btnContinue.active){
						if (btnHideStory.active && !btnHideStory.icon().visible){
							btnHideStory.setRect(btnContinue.right()+2, btnContinue.top(), 20, 21);
							align(btnHideStory);
							btnHideStory.icon().visible = true;
							btnHideStory.parent.add(new Tweener(parent, 0.5f) {
								@Override
								protected void updateValues(float progress) {
									float uiAlpha = progress;
									btnContinue.alpha(uiAlpha);
									storyBG.alpha(uiAlpha*0.8f);
									storyMessage.alpha(uiAlpha);
									btnHideStory.icon().alpha(uiAlpha);
									loadingText.alpha(uiAlpha);
									im.am = uiAlpha;
								}
							});
						} else {
							finishStory();
						}
						return true;
					}
					return false;
				}
			};
			KeyEvent.addKeyListener(storyKeys);

			btnContinue.setPos(insets.left + (w - btnContinue.width())/2f, storyMessage.bottom()+10);
			add(btnContinue);

			btnHideStory = new IconButton(Icons.CHEVRON.get()){
				@Override
				protected void onClick() {
					if (btnContinue.alpha() != 0 && btnContinue.alpha() != 1){
						return;
					}
					if (icon.visible) {
						enable(false);
						//button is effectively screen-sized, but invisible
						parent.add(new Tweener(parent, 0.5f) {
							@Override
							protected void updateValues(float progress) {
								float uiAlpha = 1 - progress;
								btnContinue.alpha(uiAlpha);
								storyBG.alpha(uiAlpha * 0.8f);
								storyMessage.alpha(uiAlpha);
								icon.alpha(uiAlpha);
								loadingText.alpha(uiAlpha);
								im.am = uiAlpha;
							}

							@Override
							protected void onComplete() {
								super.onComplete();
								setRect(0, 0, Camera.main.width, Camera.main.height);
								enable(true);
								icon.visible = false;
							}
						});
					} else {
						setRect(btnContinue.right()+2, btnContinue.top(), 20, 21);
						align(this);
						icon.visible = true;
						parent.add(new Tweener(parent, 0.5f) {
							@Override
							protected void updateValues(float progress) {
								float uiAlpha = progress;
								btnContinue.alpha(uiAlpha);
								storyBG.alpha(uiAlpha*0.8f);
								storyMessage.alpha(uiAlpha);
								icon.alpha(uiAlpha);
								loadingText.alpha(uiAlpha);
								im.am = uiAlpha;
							}
						});
					}
				}

				@Override
				protected void onPointerDown() {
					if (icon.visible) {
						super.onPointerDown();
					}
				}
			};
			btnHideStory.icon().originToCenter();
			btnHideStory.icon().angle = 180f;
			btnHideStory.setRect(btnContinue.right()+2, btnContinue.top(), 20, 21);
			align(btnHideStory);
			btnHideStory.enable(false);
			add(btnHideStory);

			btnContinue.alpha(0);
			storyBG.alpha(0);
			storyMessage.alpha(0);
			btnHideStory.icon().alpha(0);
		}

		phase = Phase.FADE_IN;
		timeLeft = fadeTime;

		//창이 뜬 채로 이 화면만 새로 만들어지면 스레드가 남아 있다. 떠나던 층이 이미 비워졌으므로 다시 옮기지 않고 창을 다시 띄운다
		if (thread == null) {
			thread = new Thread() {
				@Override
				public void run() {
					
					try {

						if (mode == Mode.GHOST) {
							GhostMode.travel();
							return;
						}

						EscapeCrystal.finishPullOut();
						GamblerTalents.finishDeparture();
						Actor.fixTime();

						switch (mode) {
							case DESCEND:
								descend();
								break;
							case ASCEND:
								ascend();
								break;
							case CONTINUE:
								CrashLog.stage( "loading" );
								restore();
								CrashLog.stage( "loaded" );
								break;
							case RESURRECT:
								resurrect();
								break;
							case RETURN:
								returnTo();
								break;
							case FALL:
								fall();
								break;
							case RESET:
								reset();
								break;
						}
						
					} catch (Exception e) {
						
						error = e;
						
					}
				}
			};
			thread.setName("Level Loading Thread");
			thread.start();
		}
		waitingTime = 0f;
	}

	private int dots = 0;
	private boolean textFadingIn = true;

	@Override
	public void update() {
		super.update();

		if (btnContinue == null || !btnContinue.isActive()) {
			waitingTime += Game.elapsed;
		}

		if (mode != Mode.FALL && dots != Math.ceil(waitingTime / ((2*fadeTime)/3f))) {
			String text = Messages.get(Mode.class, mode.name());
			dots = (int)Math.ceil(waitingTime / ((2*fadeTime)/3f))%3;
			switch (dots){
				case 1: default:
					loadingText.text(text + ".");
					break;
				case 2:
					loadingText.text(text + "..");
					break;
				case 0:
					loadingText.text(text + "...");
					break;
			}
		}

		int w = (int)(Camera.main.width - insets.left - insets.right);
		int h = (int)(Camera.main.height - insets.top - insets.bottom);
		
		switch (phase) {
		
		case FADE_IN:
			loadingText.alpha( Math.max(0, fadeTime - (timeLeft-0.333f)));
			if ((timeLeft -= Game.elapsed) <= 0) {
				phase = Phase.STATIC;
			}
			break;
			
		case FADE_OUT:
			background.acc.set(0);
			background.speed.set(0);

			loadingText.alpha( Math.min(1, timeLeft+0.333f) );

			if (btnContinue != null){
				btnContinue.alpha((timeLeft/fadeTime));
				storyMessage.alpha(btnContinue.alpha());
				storyBG.alpha(btnContinue.alpha()*0.8f);
				btnHideStory.icon().alpha(btnContinue.alpha());
			}
			
			if ((timeLeft -= Game.elapsed) <= 0) {
				//도착 메시지와 연출은 판이 이어질 때의 것이다
				if (mode == Mode.GHOST) mode = Mode.NONE;
				Game.switchScene( GameScene.class );
				KeyEvent.clearListeners(); //removes potential listener for continue
				forgetLoading();
			}
			break;
			
		case STATIC:

			//읽기 시작한 화면이 아니라 지금 떠 있는 화면이 끝난 것을 알아챈다. 그사이 화면을 돌리면 둘이 다르다
			if (!loaded && thread != null && !thread.isAlive() && error == null) {
				afterLoading();
				break;
			}

			if (btnContinue != null && textFadingIn) {
				btnContinue.alpha(Math.min(1, btnContinue.alpha() + Game.elapsed));
				storyMessage.alpha(btnContinue.alpha());
				storyBG.alpha(btnContinue.alpha()*0.8f);
				btnHideStory.icon().alpha(btnContinue.alpha());

				if (btnContinue.alpha() == 1){
					textFadingIn = false;
					btnHideStory.enable(true);
				}
			}

			//slowly pan the background side to side in portait mode, if story text is displayed
			if (btnContinue != null && !textFadingIn && Game.width < Game.height){
				if (background.speed.isZero() && background.acc.isZero()){
					background.acc.x = background.center().x >= (w+ insets.left) ? -1f : 1f;
				} else {
					float margin = 25 - insets.left;
					background.speed.x = GameMath.gate(-10, background.speed.x, 10);
					if (background.acc.x > 0 && background.x >= -margin){
						background.acc.x = -2.5f;
					} else if (background.acc.x < 0 && background.x + background.width() <= w+margin){
						background.acc.x = 2.5f;
					}
				}

			}

			if (error != null && errorShown) {
				break;
			}

			if (error instanceof LevelGenAbortedException) {

				VanishedDungeon.reportException( error );

				add( new WndLevelGenFailed( (LevelGenAbortedException) error, new Callback() {
					@Override
					public void call() {
						//생성 시작 전에 이미 저장된 판이라
						//플레이어는 타이틀 화면에서 이어함
						Mob.clearHeldAllies();
						forgetLoading();
						Game.switchScene( TitleScene.class );
					}
				} ) );
				errorShown = true;

			} else if (error != null) {
				String errorMsg;
				if (error instanceof FileNotFoundException)     errorMsg = Messages.get(this, "file_not_found");
				else if (error instanceof IOException)          errorMsg = Messages.get(this, "io_error");
				else if (error.getMessage() != null &&
						error.getMessage().equals("old save")) errorMsg = Messages.get(this, "io_error");

				//이 글은 튕김 기록으로 밖에 나갈 수 있어 플레이어가 적은 시드는 담지 않는다
				else throw new RuntimeException("fatal error occurred while moving between floors. " +
							"Seed:" + (Dungeon.customSeedText.isEmpty() ? Dungeon.seed : "custom") + " depth:" + Dungeon.depth, error);

				CrashLog.continueFinished();
				add( new WndError( errorMsg ) {
					public void onBackPressed() {
						super.onBackPressed();
						forgetLoading();
						Game.switchScene( StartScene.class );
					}
				} );
				errorShown = true;
			} else if (thread != null && (int)waitingTime == 10){
				waitingTime = 11f;
				String s = "";
				for (StackTraceElement t : thread.getStackTrace()){
					s += "\n";
					s += t.toString();
				}
				//we care about reporting game logic exceptions, not slow IO
				if (!s.contains("FileUtils.bundle")){
					VanishedDungeon.reportException(
							new RuntimeException("waited more than 10 seconds on levelgen. " +
									"Seed:" + Dungeon.seed + " depth:" + Dungeon.depth + " trace:" +
									s));
				}
			}
			break;
		}

		if (mode == Mode.FALL) {
			loadingText.setPos(
					//the randomization is effectively -2 to +2
					// we don't use the generator stack as levelgen may be occurring
					// and we don't want to accidentally use a seeded generator
					(w + insets.left - loadingText.width() - 4) + 4*(Random.Float(false)-0.5f),
					(h + insets.top - loadingText.height() - 6) + 4*(Random.Float(false)-0.5f)
			);
			align(loadingText);
		}
	}

	private void finishStory(){
		phase = Phase.FADE_OUT;
		timeLeft = fadeTime;
		btnContinue.enable(false);
		Document.INTROS.readPage(introPage);
		introPage = null;
	}

	@Override
	public void destroy() {
		super.destroy();
		//읽는 도중에 화면이 새로 만들어지면 치워진 단추가 키를 가로챈다
		if (storyKeys != null) KeyEvent.removeKeyListener(storyKeys);
	}

	private static void forgetLoading(){
		thread = null;
		error = null;
		introPage = null;
	}

	//메뉴에 와 있으면 끝난 층 옮기기는 지난 판의 것이다. 안드로이드는 앱을 닫아도 정적 값이 남아 다음에 여는 판이 이어받는다
	static void forgetFinishedLoading(){
		if (thread != null && !thread.isAlive()) forgetLoading();
	}

	private boolean loaded = false;

	private void afterLoading(){
		loaded = true;
		if (!GhostMode.active()) Extras.onLevelEntered( Dungeon.level );
		if (btnContinue != null){
			btnContinue.visible = true;
			float alpha = btnContinue.alpha();
			btnContinue.enable(true);
			btnContinue.alpha(alpha);
			phase = Phase.STATIC;
		} else {
			phase = Phase.FADE_OUT;
			timeLeft = fadeTime;
		}

	}

	//지은 층이라도 한 번도 저장하지 못했으면 파일이 없다. 같은 시드로 다시 짓는다
	public static Level savedOrNewLevel() throws IOException {
		boolean saved = Dungeon.levelHasBeenGenerated( Dungeon.depth, Dungeon.branch )
				&& FileUtils.fileExists( GamesInProgress.depthFile( GamesInProgress.curSlot, Dungeon.depth, Dungeon.branch ) );
		return saved ? Dungeon.loadLevel( GamesInProgress.curSlot ) : Dungeon.newLevel();
	}

	//떠난 층에 남은 소환수가 있으면(남기던 때의 세이브) 들어서며 거둔다. 금고와 투기장에서 돌아올 때는 멈춰 둔 그대로 둔다
	private static Level enteredLevel() throws IOException {
		boolean paused = EscapeCrystal.pausedPlace();
		Level level = savedOrNewLevel();
		if (!paused) Mob.recallLeftSummons( level );
		return level;
	}

	private void descend() throws IOException {

		if (Dungeon.hero == null) {
			Mob.clearHeldAllies();
			GamesInProgress.clearLeftFloors();
			Dungeon.init();
			GameLog.wipe();

			//When debugging, we may start a game at a later depth to quickly test something
			// if this happens, the games quickly generates all prior levels on branch 0 first,
			// which ensures levelgen consistency with a regular game that was played to that depth.
			if (DeviceCompat.isDebug()){
				int trueDepth = Dungeon.depth;
				int trueBranch = Dungeon.branch;
				for (int i = 1; i < trueDepth + (trueBranch == 0 ? 0 : 1); i++){
					if (!Dungeon.levelHasBeenGenerated(i, 0)){
						Dungeon.depth = i;
						Dungeon.branch = 0;
						Dungeon.level = Dungeon.newLevel();
						Dungeon.saveLevel(GamesInProgress.curSlot);
					}
				}
				Dungeon.depth = trueDepth;
				Dungeon.branch = trueBranch;
			}

			Level level = Dungeon.newLevel();
			Dungeon.switchLevel( level, -1 );
		} else {
			if (curTransition.destBranch != Dungeon.branch && Dungeon.depth >= 16 && Dungeon.depth <= 20) {
				Mob.recallSummons(Dungeon.level, curTransition.destDepth, curTransition.destBranch);
				WandOfLivingEarth.EarthGuardian.recallAll(Dungeon.level);
				//FIXME avoids holding allies when entering city quest area, this is very sloppy though
				// perhaps holding allies could be a property of the transition?
			} else {
				Mob.holdAlliesLeavingFloor(Dungeon.level, curTransition.destDepth, curTransition.destBranch);
			}
			ThreadOfRegret.onLeaveFloor(curTransition.destDepth);
			Dungeon.trySaveAll();
			ArrayList<Item> brought = takeFloorItems();

			Level level;
			Dungeon.depth = curTransition.destDepth;
			Dungeon.branch = curTransition.destBranch;

			level = enteredLevel();

			LevelTransition destTransition = level.getTransition(curTransition.destType);
			curTransition = null;
			arriveWith( brought, level, level.arrivalCell( destTransition ) );
		}

	}

	//TODO atm falling always just increments depth by 1, do we eventually want to roll it into the transition system?
	private void fall() throws IOException {
		
		Mob.holdAlliesLeavingFloor( Dungeon.level, Dungeon.depth + 1, Dungeon.level instanceof IasonLevel ? 0 : Dungeon.branch );
		
		//이아손과 싸우다 떨어지면 진 것이라 다시 만날 수 없다
		if (Iason.fightActive()) {
			Iason.endFightForGood();
			bringFloorItems = true;
			Extras.onHeroFell();
		}

		Buff.affect( Dungeon.hero, Chasm.Falling.class );
		ThreadOfRegret.onLeaveFloor(Dungeon.depth + 1);
		Dungeon.trySaveAll();
		ArrayList<Item> brought = takeFloorItems();

		Level level;
		if (Dungeon.level instanceof IasonLevel) Dungeon.branch = 0;
		Dungeon.depth++;
		level = enteredLevel();
		arriveWith( brought, level, level.fallCell( fallIntoPit ) );
	}

	private void ascend() throws IOException {
		if (curTransition.destBranch != Dungeon.branch && Dungeon.depth >= 16 && Dungeon.depth <= 20) {
			Mob.recallSummons(Dungeon.level, curTransition.destDepth, curTransition.destBranch);
			WandOfLivingEarth.EarthGuardian.recallAll(Dungeon.level);
			//FIXME avoids holding allies when entering city quest area, this is very sloppy though
			// perhaps holding allies could be a property of the transition?
		} else {
			Mob.holdAlliesLeavingFloor(Dungeon.level, curTransition.destDepth, curTransition.destBranch);
		}
		Dungeon.trySaveAll();
		ArrayList<Item> brought = takeFloorItems();

		Level level;
		Dungeon.depth = curTransition.destDepth;
		Dungeon.branch = curTransition.destBranch;

		level = enteredLevel();

		LevelTransition destTransition = level.getTransition(curTransition.destType);
		curTransition = null;
		arriveWith( brought, level, level.arrivalCell( destTransition ) );
	}
	
	private void returnTo() throws IOException {
		Mob.holdAlliesLeavingFloor( Dungeon.level, returnDepth, returnBranch );
		if (resetLeftLevel) {
			resetLeftLevel = false;
			rebuildSealedLevel();
		}
		Dungeon.trySaveAll();
		ArrayList<Item> brought = takeFloorItems();

		Level level;
		Dungeon.depth = returnDepth;
		Dungeon.branch = returnBranch;
		level = enteredLevel();

		if (returnPos >= 0 && (returnPos >= level.length() || !level.passable[returnPos])) returnPos = level.entrance();
		arriveWith( brought, level, returnPos );
	}

	private static ArrayList<Item> takeFloorItems() {
		if (!bringFloorItems) return new ArrayList<>();
		bringFloorItems = false;
		ArrayList<Item> items = floorItemsOfArena();
		for (Item i : items) {
			if (i instanceof LostBackpack) Notes.remove( Notes.Landmark.LOST_PACK );
		}
		return items;
	}

	private static void arriveWith( ArrayList<Item> brought, Level level, int pos ) {
		Dungeon.switchLevel( level, pos );
		if (brought.isEmpty()) return;
		dropAtHero( level, brought );
		for (Item i : brought) {
			if (i instanceof LostBackpack) Notes.add( Notes.Landmark.LOST_PACK );
		}
		//switchLevel은 떨구기 전에 저장한다
		Dungeon.trySaveAll();
	}

	private static ArrayList<Item> floorItemsOfArena() {
		ArrayList<Item> items = new ArrayList<>();
		for (Item i : Dungeon.level.getItemsToPreserveFromSealedResurrect()) {
			//판가이온의 광산을 나가면 사라지는 곡괭이
			if (!(i instanceof ThracianPickaxe)) items.add( i );
		}
		return items;
	}

	private static void dropAtHero( Level level, ArrayList<Item> items ) {
		for (Item i : items) level.drop( i, Dungeon.hero.pos );
	}

	//앙크로 잠긴 층에서 되살아날 때와 같이 층을 새로 짓고, 바닥에 둔 아이템만 옮겨 둔다
	private static void rebuildSealedLevel() {
		ArrayList<Item> preservedItems = Dungeon.level.getItemsToPreserveFromSealedResurrect();
		if (GorgonMerchant.fightRoom() != null && Dungeon.hero.buff(AscensionChallenge.class) != null){
			Dungeon.hero.buff(AscensionChallenge.class).gorgonGone();
		}
		Level fresh = Dungeon.newLevel();
		for (Item i : preservedItems){
			fresh.drop(i, respawnCell(fresh, null));
		}
		Dungeon.level = fresh;
	}
	
	private void restore() throws IOException {
		
		Mob.clearHeldAllies();

		GameLog.wipe();

		Dungeon.loadGame( GamesInProgress.curSlot );
		if (Dungeon.depth == -1) {
			Dungeon.depth = Statistics.deepestFloor;
			Dungeon.switchLevel( savedOrNewLevel(), -1 );
		} else {
			Level level = savedOrNewLevel();
			Dungeon.switchLevel( level, Dungeon.hero.pos );
		}
	}
	
	private static int respawnCell( Level level, Char ch ) {
		int cell = level.randomRespawnCell( ch );
		return cell == -1 ? level.entrance() : cell;
	}

	private void resurrect() throws IOException {
		
		//숨겨진 보스 갈래에서 쓰러지면 본 층에서 되살아난다
		boolean leavesBranch = Dungeon.branch != 0 && (Sisyphus.fightActive() || Pangaion.fightActive() || Moirai.fightActive() || Aion.fightActive() || Pandora.fightActive());
		if (leavesBranch) Mob.holdAlliesLeavingFloor( Dungeon.level, Dungeon.depth, 0 );
		else Mob.holdAllies( Dungeon.level );
		//갈래에는 다시 갈 수 없으므로 바닥에 남은 것을 함께 옮김
		ArrayList<Item> brought = leavesBranch ? floorItemsOfArena() : new ArrayList<>();

		Level level;
		if (Aion.fightActive()) {
			AionLevel arena = (AionLevel) Dungeon.level;
			int returnCell = arena.returnCell();
			Aion.endFightForGood();
			Dungeon.hero.resurrect();
			Dungeon.branch = arena.returnBranch();
			level = enteredLevel();
			if (returnCell < 0 || returnCell >= level.length() || !level.passable[returnCell]) returnCell = level.entrance();
			Dungeon.hero.pos = returnCell;
			level.drop(new LostBackpack(), Dungeon.hero.pos);
		} else if (Iason.fightActive()) {
			Iason.endFightForGood();
			Dungeon.hero.resurrect();
			level = Dungeon.level;
			Dungeon.hero.pos = respawnCell(level, Dungeon.hero);
			level.drop(new LostBackpack(), Dungeon.hero.pos);
		} else if (Sisyphus.fightActive()) {
			Sisyphus.endFightForGood();
			Dungeon.hero.resurrect();
			Dungeon.branch = 0;
			level = enteredLevel();
			Dungeon.hero.pos = SisyphusLevel.besideStairs( level );
			level.drop(new LostBackpack(), Dungeon.hero.pos);
		} else if (Pangaion.fightActive()) {
			Pangaion.endFightForGood();
			Dungeon.hero.resurrect();
			Dungeon.branch = 0;
			level = enteredLevel();
			Dungeon.hero.pos = PangaionLevel.besideEntrance( level );
			level.drop(new LostBackpack(), Dungeon.hero.pos);
		} else if (Moirai.fightActive()) {
			int returnCell = ((MoiraiLevel) Dungeon.level).returnCell();
			Moirai.endFightForGood();
			Dungeon.hero.resurrect();
			Dungeon.branch = 0;
			level = enteredLevel();
			if (returnCell < 0 || returnCell >= level.length() || !level.passable[returnCell]) returnCell = level.entrance();
			Dungeon.hero.pos = returnCell;
			level.drop(new LostBackpack(), Dungeon.hero.pos);
		} else if (Pandora.fightActive()) {
			PandoraLevel arena = (PandoraLevel) Dungeon.level;
			int returnCell = arena.returnCell();
			Pandora.endFightForGood();
			Dungeon.hero.resurrect();
			Dungeon.depth = arena.returnDepth();
			Dungeon.branch = arena.returnBranch();
			level = enteredLevel();
			if (returnCell < 0 || returnCell >= level.length() || !level.passable[returnCell]) returnCell = level.entrance();
			Dungeon.hero.pos = returnCell;
			level.drop(new LostBackpack(), Dungeon.hero.pos);
		} else if (Smintheus.fightActive()) {
			Smintheus.endFightForGood();
			Dungeon.hero.resurrect();
			level = Dungeon.level;
			Dungeon.hero.pos = respawnCell(level, Dungeon.hero);
			level.drop(new LostBackpack(), Dungeon.hero.pos);
		} else if (Dungeon.level.locked) {
			ArrayList<Item> preservedItems = Dungeon.level.getItemsToPreserveFromSealedResurrect();

			boolean gorgonFight = GorgonMerchant.fightRoom() != null;

			Dungeon.hero.resurrect();
			if (gorgonFight && Dungeon.hero.buff(AscensionChallenge.class) != null){
				Dungeon.hero.buff(AscensionChallenge.class).gorgonGone();
			}
			level = Dungeon.newLevel();
			Dungeon.hero.pos = respawnCell(level, Dungeon.hero);

			for (Item i : preservedItems){
				level.drop(i, respawnCell(level, null));
			}
			level.drop(new LostBackpack(), gorgonFight ? Dungeon.hero.pos : respawnCell(level, null));

		} else {
			level = Dungeon.level;
			BArray.setFalse(level.heroFOV);
			BArray.setFalse(level.visited);
			BArray.setFalse(level.mapped);
			int invPos = Dungeon.hero.pos;
			int tries = 0;
			do {
				Dungeon.hero.pos = level.randomRespawnCell(Dungeon.hero);
				tries++;

			//prevents spawning on traps or plants, prefers farther locations first
			} while (tries < Level.MAX_CELL_TRIES
					&& (Dungeon.hero.pos == -1
					|| level.traps.get(Dungeon.hero.pos) != null
					|| (level.plants.get(Dungeon.hero.pos) != null && tries < 500)
					|| level.trueDistance(invPos, Dungeon.hero.pos) <= 30 - (tries/10)));
			if (Dungeon.hero.pos == -1 || level.traps.get(Dungeon.hero.pos) != null) Dungeon.hero.pos = level.entrance();

			//directly trample grass
			if (level.map[Dungeon.hero.pos] == Terrain.HIGH_GRASS || level.map[Dungeon.hero.pos] == Terrain.FURROWED_GRASS){
				level.map[Dungeon.hero.pos] = Terrain.GRASS;
			}
			Dungeon.hero.resurrect();
			level.drop(new LostBackpack(), invPos);
		}

		dropAtHero( level, brought );
		Notes.add(Notes.Landmark.LOST_PACK);

		Dungeon.switchLevel( level, Dungeon.hero.pos );
	}

	private void reset() throws IOException {
		
		Mob.holdAllies( Dungeon.level );

		SpecialRoom.resetPitRoom(Dungeon.depth+1);

		Level level = Dungeon.newLevel();
		Dungeon.switchLevel( level, level.entrance() );
	}
	
	@Override
	protected void onBackPressed() {
		//Do nothing
	}
}
