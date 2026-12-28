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

package dev.catailog.vanisheddungeon.sprites;

import dev.catailog.vanisheddungeon.effects.EffectLook;
import dev.catailog.vanisheddungeon.extras.Extras;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.replay.Replay;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.effects.DarkBlock;
import dev.catailog.vanisheddungeon.effects.EmoIcon;
import dev.catailog.vanisheddungeon.effects.Flare;
import dev.catailog.vanisheddungeon.effects.FloatingText;
import dev.catailog.vanisheddungeon.effects.IceBlock;
import dev.catailog.vanisheddungeon.effects.BloodPulse;
import dev.catailog.vanisheddungeon.effects.GlowBlock;
import dev.catailog.vanisheddungeon.effects.Restraining;
import dev.catailog.vanisheddungeon.effects.Restraint;
import dev.catailog.vanisheddungeon.effects.ShieldHalo;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.effects.Splash;
import dev.catailog.vanisheddungeon.effects.TorchHalo;
import dev.catailog.vanisheddungeon.effects.particles.FlameParticle;
import dev.catailog.vanisheddungeon.effects.particles.ShadowParticle;
import dev.catailog.vanisheddungeon.effects.particles.SnowParticle;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import dev.catailog.vanisheddungeon.ui.CharHealthIndicator;
import dev.catailog.vanisheddungeon.windows.WndInfoCell;
import com.watabou.glwrap.Matrix;
import com.watabou.glwrap.Vertexbuffer;
import com.watabou.gltextures.SmartTexture;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Image;
import com.watabou.noosa.Visual;
import com.watabou.noosa.Game;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.NoosaScript;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.noosa.tweeners.PosTweener;
import com.watabou.noosa.tweeners.Tweener;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import com.watabou.utils.RectF;

import java.nio.Buffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;

public class CharSprite extends MovieClip implements Tweener.Listener, MovieClip.Listener {
	
	// Color constants for floating text
	public static final int DEFAULT		= 0xFFFFFF;
	public static final int POSITIVE	= 0x00FF00;
	public static final int NEGATIVE	= 0xFF0000;
	public static final int WARNING		= 0xFF8800;
	public static final int NEUTRAL		= 0xFFFF00;
	public static final int GOLD		= 0xFFFF00;
	public static final int ENERGY		= 0x44CCFF;

	//문장 전체에는 쓰지 않는다. 문장 색과 같아지면 강조가 묻힌다
	public static final int LOG_HIGHLIGHT	= ENERGY;
	public static final int LOG_NAME		= 0xFFFF44;
	
	public static final float DEFAULT_MOVE_INTERVAL = 0.1f;
	private static float moveInterval = DEFAULT_MOVE_INTERVAL;
	private static final float FLASH_INTERVAL	= 0.05f;

	//the amount the sprite is raised from flat when viewed in a raised perspective
	public static final int STANDING_RAISE = 6;
	protected float perspectiveRaise    = STANDING_RAISE / 16f; //6 pixels

	//the width and height of the shadow are a percentage of sprite size
	//offset is the number of pixels the shadow is moved down or up (handy for some animations)
	protected boolean renderShadow  = false;
	protected float shadowWidth     = 1.2f;
	protected float shadowHeight    = 0.25f;
	protected float shadowOffset    = 0.25f;

	public boolean visibleOutOfFFOV = false;

	public enum State {
		BURNING, LEVITATING, INVISIBLE, PARALYSED, FROZEN, ILLUMINATED, CHILLED, DARKENED, MARKED, HEALING, SHIELDED, HEARTS, GLOWING, AURA, BLOOD_PULSE
	}
	
	protected Animation idle;
	protected Animation run;
	protected Animation attack;
	protected Animation operate;
	protected Animation zap;
	protected Animation die;
	
	protected Callback animCallback;
	
	protected PosTweener motion;
	
	protected Emitter burning;
	protected Emitter chilled;
	protected Emitter marked;
	protected Emitter levitation;
	protected Emitter healing;
	protected Emitter hearts;
	
	protected IceBlock iceBlock;
	protected DarkBlock darkBlock;
	protected GlowBlock glowBlock;
	protected BloodPulse bloodPulse;
	protected TorchHalo light;
	protected ShieldHalo shield;
	protected AlphaTweener invisible;
	protected Flare aura;
	
	protected EmoIcon emo;
	protected CharHealthIndicator health;

	private volatile Restraint heldBy;
	private volatile int strands;
	//장면을 새로 열 때처럼 이미 묶여 있던 것은 묶이는 동작 없이 보임
	private volatile boolean heldBefore = false;
	private boolean linking = false;
	private Restraining restraining, loosened;

	private Tweener jumpTweener;
	private Callback jumpCallback;

	protected float flashTime = 0;
	
	protected boolean sleeping = false;

	public Char ch;

	//기록에 남길 지금의 겉모습
	public Look look() {
		return new Look( this );
	}

	public static class Look {
		final Animation idle, run, die, held;
		final boolean flipped;
		public final boolean visible;
		public final Class<? extends CharSprite> type;

		private Look( CharSprite sprite ) {
			idle = sprite.idle;
			run = sprite.run;
			die = sprite.die;
			held = sprite.curAnim != null && sprite.curAnim.looped && sprite.curAnim != run ? sprite.curAnim : null;
			flipped = sprite.flipHorizontal;
			visible = sprite.visible;
			type = sprite.getClass();
		}
	}

	//동작이 끝나도 판을 이어 가는 처리(공격 명중 등)를 부르지 않고 선 자세로만 돌아간다
	public void actOut() {
		listener = anim -> {
			if (anim == die) onComplete( anim );
			else if (!anim.looped) idle();
		};
	}

	public void wear( Look look ) {
		boolean standing = curAnim == idle;
		if (look.idle != null) idle = look.idle;
		if (look.run != null) run = look.run;
		if (curAnim != die && look.die != null) die = look.die;
		visible = look.visible;
		if (isMoving || curAnim == die) return;
		flipHorizontal = look.flipped;
		if (standing && curAnim != idle) idle();
		if (look.held != null && curAnim != null && curAnim.looped) play( look.held );
	}

	public void act( Animation anim, boolean flipped ) {
		flipHorizontal = flipped;
		play( anim );
	}

	//used to prevent the actor associated with this sprite from acting until movement completes
	public volatile boolean isMoving = false;
	
	public CharSprite() {
		super();
		listener = this;
	}
	
	@Override
	public void play(Animation anim) {
		//Shouldn't interrupt the dieing animation
		if (curAnim == null || curAnim != die) {
			if (anim != curAnim || !anim.looped) Replay.anim( this, anim );
			super.play(anim);
		}
	}
	
	//몸통의 왼쪽 끝. 오른쪽을 보는 시트 그림 기준이고, 왼쪽을 보면 bodyX()가 프레임 안에서 뒤집음
	protected float bodyLeft(){
		return 0;
	}

	public float bodyX(){
		float left = bodyLeft();
		return x + (flipHorizontal ? width() - left - bodyWidth() : left);
	}

	public float bodyY(){
		return y;
	}

	public float bodyWidth(){
		return width();
	}

	public float bodyHeight(){
		return height() - (bodyY() - y);
	}

	//속박이 감는 범위. 몸통을 따로 정하지 않았으면 서 있는 그림이 실제로 그려진 열
	public float graspX(){
		if (!bodyIsFrame()) return bodyX();
		float[] columns = graspColumns();
		return x + (flipHorizontal ? width() - columns[0] - columns[1] : columns[0]);
	}

	public float graspWidth(){
		return bodyIsFrame() ? graspColumns()[1] : bodyWidth();
	}

	public float graspHeight(){
		if (!bodyIsFrame() || idle == null || idle.frames == null) return bodyHeight();
		return height() - rowsOf( this, idle.frames )[0];
	}

	private float[] graspColumns;
	private Animation graspedIdle;

	private float[] graspColumns(){
		if (idle == null || idle.frames == null) return new float[]{ 0, width() };
		if (graspedIdle != idle){
			graspColumns = columnsOf( this, idle.frames );
			graspedIdle = idle;
		}
		return graspColumns;
	}

	//상태 효과(연소, 냉기 입자, 빛, 방패 등)가 덮는 범위
	//공격, 죽음 동작 때문에 프레임이 몸보다 큰 스프라이트는 몸통만 덮고, 몸통을 따로 정하지 않았으면 프레임 그대로
	private final Visual effectArea = new Visual( 0, 0, 0, 0 );

	public Visual effectArea(){
		if (bodyIsFrame()) return this;
		followBody();
		return effectArea;
	}

	private boolean bodyIsFrame(){
		return bodyX() == x && bodyY() == y && bodyWidth() == width();
	}

	//입자는 매 프레임 이 범위를 다시 읽으므로 움직이거나 돌아서도 몸통을 따라감
	private void followBody(){
		effectArea.x = bodyX();
		effectArea.y = bodyY();
		effectArea.width = bodyWidth();
		effectArea.height = bodyHeight();
	}

	//프레임은 높이와 상관없이 같은 바닥에 서 있으므로 키 큰 몸통의 중간이 프레임 중간이 아님
	//겨냥하거나 나오는 것은 몸통 기준
	@Override
	public PointF center() {
		return new PointF( x + width() / 2, (bodyY() + y + height()) / 2 );
	}

	@Override
	public PointF center( Visual v ) {
		return new PointF( x + (width() - v.width()) / 2f, (bodyY() + y + height() - v.height()) / 2f );
	}

	public void link( Char ch ) {
		linkVisuals( ch );
		
		this.ch = ch;
		ch.sprite = this;
		
		place( ch.pos );
		turnTo( ch.pos, Random.Int( Dungeon.level.length() ) );
		renderShadow = true;
		
		if (ch != Dungeon.hero) {
			if (health == null) {
				health = new CharHealthIndicator(ch);
			} else {
				health.target(ch);
			}
		}

		linking = true;
		ch.updateSpriteState();
		linking = false;
	}

	@Override
	public void destroy() {
		super.destroy();
		if (ch != null && ch.sprite == this){
			ch.sprite = null;
		}
		if (restraining != null) restraining.destroy();
		if (loosened != null) loosened.destroy();
	}

	public CharSprite lieDead(){
		if (die != null && die.frames != null && die.frames.length > 0) {
			play( die );
			frame( die.frames[die.frames.length - 1] );
			paused = true;
		}
		return this;
	}

	public void linkVisuals( Char ch ){
		//do nothin by default
	}
	
	public PointF worldToCamera( int cell ) {
		
		final int csize = DungeonTilemap.SIZE;
		
		return new PointF(
			PixelScene.align(Camera.main, ((cell % Dungeon.level.width()) + 0.5f) * csize - width() * 0.5f),
			PixelScene.align(Camera.main, ((cell / Dungeon.level.width()) + 1.0f) * csize - height() - csize * perspectiveRaise)
		);
	}
	
	//조사 창이 칸 위에 얹어 보이는 그림
	public Image onCell( int cell ) {
		standing();
		return WndInfoCell.onCell( cell, this, cellRaise(), curAnim == null ? null : curAnim.frames, curAnim == null ? 0 : curAnim.delay );
	}

	//나타나는 동작부터 하는 그림(텐구)도 창에서는 선 자세로 보인다
	public CharSprite standing() {
		if (idle != null && (curAnim == null || !curAnim.looped)) idle();
		return this;
	}

	//칸 아래끝에서 그림 아래끝까지 올라간 픽셀 수
	public float cellRaise() {
		return perspectiveRaise * DungeonTilemap.SIZE;
	}

	public void place( int cell ) {
		point( worldToCamera( cell ) );
	}
	
	public void showStatus( int color, String text, Object... args ) {
		showStatusWithIcon(color, text, FloatingText.NO_ICON, args);
	}

	public void showStatusWithIcon( int color, String text, int icon, Object... args ) {
		Replay.health( this );
		if (visible) {
			if (args.length > 0) {
				text = Messages.format( text, args );
			}
			float x = destinationCenter().x;
			float y = destinationCenter().y - height()/2f;
			int pos = DungeonTilemap.worldToTile(x, y + height(), Dungeon.level.width());
			if (ch != null) {
				FloatingText.show( x, y, pos, text, color, icon, true );
			} else {
				FloatingText.show( x, y, -1, text, color, icon, true );
			}
		}
	}
	
	public void idle() {
		play(idle);
	}

	private float steady = 0;

	//머리에 무엇을 씌우는 동안 서 있는 동작만 첫 그림에 멈춤. 걷기나 공격은 그대로 재생됨
	public void holdIdle( float seconds ) {
		steady = seconds;
	}

	@Override
	protected synchronized void updateAnimation() {
		if (steady > 0) {
			steady -= Game.elapsed;
			if (curAnim != null && curAnim == idle) {
				if (curFrame != 0) {
					curFrame = 0;
					frame( idle.frames[0] );
				}
				frameTimer = 0;
				return;
			}
		}
		super.updateAnimation();
	}
	
	public void move( int from, int to ) {
		Replay.step( this, from, to, moveInterval );
		turnTo( from , to );

		play( run );
		
		motion = new PosTweener( this, worldToCamera( to ), moveInterval );
		motion.listener = this;
		parent.add( motion );

		isMoving = true;
		
		if (visible && Dungeon.level.water[from] && ch != null && !ch.flying) {
			GameScene.ripple( from );
		}

	}
	
	//둘이 자리를 바꿀 때. 걷지 않고 보던 쪽을 본 채, 처음에 빠르고 끝에서 느려지며 미끄러진다
	public void slide( int from, int to ) {
		Replay.push( this, from, to, moveInterval );
		interruptMotion();
		idle();

		motion = new PosTweener( this, worldToCamera( to ), moveInterval ) {
			@Override
			protected void updateValues( float progress ) {
				super.updateValues( progress * (2 - progress) );
			}
		};
		motion.listener = this;
		parent.add( motion );

		isMoving = true;

		if (visible && Dungeon.level.water[from] && ch != null && !ch.flying) {
			GameScene.ripple( from );
		}
	}

	public static float[] drawnColumns( Image image ){
		//그림 칸이 없는 그림(입자만 그리는 아이콘, 다른 아이콘을 감싼 아이콘)은 frame()이 없어 폭 전체를 그린 것으로 본다
		if (image.texture == null) return new float[]{ 0, image.width() };
		RectF[] frames = { image.frame() };
		if (image instanceof CharSprite){
			CharSprite sprite = (CharSprite) image;
			if (!sprite.paused && sprite.curAnim != null && sprite.curAnim.frames != null && sprite.curAnim.frames.length > 0){
				frames = sprite.curAnim.frames;
			}
		}
		return columnsOf( image, frames );
	}

	public static float[] drawnRows( Image image ){
		if (image.texture == null) return new float[]{ 0, image.height() };
		RectF[] frames = { image.frame() };
		if (image instanceof CharSprite){
			CharSprite sprite = (CharSprite) image;
			if (!sprite.paused && sprite.curAnim != null && sprite.curAnim.frames != null && sprite.curAnim.frames.length > 0){
				frames = sprite.curAnim.frames;
			}
		}
		return rowsOf( image, frames );
	}

	//그림 칸은 빈 여백이 커서 그대로 작은 칸에 줄이면 너무 작아지므로, 서 있는 모습의 모든 그림에서 그린 부분만 잘라 그대로 움직인다
	//새 소식 줄처럼 게임 밖 작은 칸에 넣는 아이콘. 게임에서 스프라이트에 따로 붙는 효과가 있으면 덮어써 같이 그린다
	public Image smallIcon(){
		return idleIcon( this );
	}

	//의장대장처럼 같은 시트에 색만 입혀 구분하는 스프라이트가 있어 색도 옮긴다
	public static MovieClip idleIcon( CharSprite sprite ){
		sprite.idle();
		MovieClip clip = idleIcon( sprite.texture, sprite.curAnim );
		clip.rm = sprite.rm; clip.gm = sprite.gm; clip.bm = sprite.bm; clip.am = sprite.am;
		clip.ra = sprite.ra; clip.ga = sprite.ga; clip.ba = sprite.ba; clip.aa = sprite.aa;
		return clip;
	}

	public static MovieClip idleIcon( SmartTexture texture, Animation idle ){
		Image probe = new Image( texture );
		probe.frame( idle.frames[0] );
		float[] cols = columnsOf( probe, idle.frames );
		float[] rows = rowsOf( probe, idle.frames );
		float tw = texture.width, th = texture.height;
		RectF[] frames = new RectF[idle.frames.length];
		for (int i = 0; i < frames.length; i++){
			RectF f = idle.frames[i];
			frames[i] = new RectF( f.left + cols[0] / tw, f.top + rows[0] / th,
					f.left + (cols[0] + cols[1]) / tw, f.top + (rows[0] + rows[1]) / th );
		}
		MovieClip clip = new MovieClip( texture );
		clip.play( idle.clone().frames( frames ) );
		return clip;
	}

	//한 칸짜리 그림을 그린 부분만 남게 잘라, 작은 칸에서 빈 여백 없이 가운데에 오게 한다
	public static void cropToDrawn( Image image ){
		float[] cols = drawnColumns( image );
		float[] rows = drawnRows( image );
		RectF f = image.frame();
		float tw = image.texture.width, th = image.texture.height;
		image.frame( new RectF( f.left + cols[0] / tw, f.top + rows[0] / th,
				f.left + (cols[0] + cols[1]) / tw, f.top + (rows[0] + rows[1]) / th ) );
	}

	private static float[] rowsOf( Image image, RectF[] frames ){
		SmartTexture tex = image.texture;
		if (tex == null || tex.bitmap == null || frames.length == 0 || frames[0] == null){
			return new float[]{0, image.height()};
		}
		int top = Integer.MAX_VALUE, bottom = -1;
		for (RectF f : frames){
			int x0 = Math.round( f.left * tex.width ), x1 = Math.round( f.right * tex.width );
			int y0 = Math.round( f.top * tex.height ), y1 = Math.round( f.bottom * tex.height );
			for (int y = y0; y < y1; y++){
				for (int x = x0; x < x1; x++){
					if ((tex.getPixel( x, y ) >>> 24) != 0){
						top = Math.min( top, y - y0 );
						bottom = Math.max( bottom, y - y0 );
						break;
					}
				}
			}
		}
		if (bottom < 0){
			return new float[]{0, image.height()};
		}
		return new float[]{top * image.scale.y, (bottom - top + 1) * image.scale.y};
	}

	private static float[] columnsOf( Image image, RectF[] frames ){
		SmartTexture tex = image.texture;
		if (tex == null || tex.bitmap == null || frames.length == 0 || frames[0] == null){
			return new float[]{0, image.width()};
		}
		StringBuilder key = new StringBuilder().append(System.identityHashCode(tex));
		for (RectF f : frames){
			key.append(':').append(f.left).append(',').append(f.right).append(',').append(f.top);
		}
		int[] cols = DRAWN_COLUMNS.get(key.toString());
		if (cols == null){
			cols = opaqueColumns(tex, frames);
			DRAWN_COLUMNS.put(key.toString(), cols);
		}
		if (cols[1] < 0){
			return new float[]{0, image.width()};
		}
		return new float[]{cols[0] * image.scale.x, (cols[1] - cols[0] + 1) * image.scale.x};
	}

	private static final HashMap<String, int[]> DRAWN_COLUMNS = new HashMap<>();

	private float[] standingColumns;

	//스프라이트 위에 붙는 표시(경계, 물음표, 수면)는 서 있는 모습의 오른쪽 위 모서리 위에 둠
	//스프라이트가 몸통을 따로 지정하면 몸통(체력바가 따르는 것), 아니면 idle과 run 프레임이 그려지는 열 기준
	//그래서 돌진, 휘두르기, 죽음 때문에 넓어진 프레임이 표시를 밀어내지 않음
	public float markRight(){
		if (bodyX() != x || bodyWidth() != width()){
			return bodyX() + bodyWidth();
		}
		if (standingColumns == null){
			ArrayList<RectF> frames = new ArrayList<>();
			if (idle != null && idle.frames != null) frames.addAll( Arrays.asList( idle.frames ) );
			if (run != null && run.frames != null) frames.addAll( Arrays.asList( run.frames ) );
			standingColumns = frames.isEmpty() ? new float[]{0, width()} : columnsOf( this, frames.toArray( new RectF[0] ) );
		}
		return x + standingColumns[0] + standingColumns[1];
	}

	public float markTop(){
		return bodyY();
	}

	private static int[] opaqueColumns( SmartTexture tex, RectF[] frames ){
		int left = Integer.MAX_VALUE, right = -1;
		for (RectF f : frames){
			int x0 = Math.round( f.left * tex.width ), x1 = Math.round( f.right * tex.width );
			int y0 = Math.round( f.top * tex.height ), y1 = Math.round( f.bottom * tex.height );
			for (int x = x0; x < x1; x++){
				for (int y = y0; y < y1; y++){
					if ((tex.getPixel( x, y ) >>> 24) != 0){
						left = Math.min( left, x - x0 );
						right = Math.max( right, x - x0 );
						break;
					}
				}
			}
		}
		return new int[]{left, right};
	}

	//한 칸에서 다른 칸까지 주어진 시간 동안 run 애니메이션으로 곧장 달린 뒤 idle로 서서 콜백
	//여러 칸을 한 번에 가는 돌진용. move()는 한 걸음 시간에 그걸 건너버림
	public void dash( int from, int to, float duration, final Callback callback ){
		Replay.dash( this, from, to, duration );
		turnTo( from, to );
		play( run );
		PosTweener rush = new PosTweener( this, worldToCamera( to ), duration );
		rush.listener = new Tweener.Listener() {
			@Override
			public void onComplete( Tweener tweener ) {
				idle();
				if (callback != null) callback.call();
			}
		};
		parent.add( rush );
	}

	public static void setMoveInterval( float interval){
		moveInterval = interval;
	}
	
	//returns where the center of this sprite will be after it completes any motion in progress
	public PointF destinationCenter(){
		PosTweener motion = this.motion;
		if (motion != null && motion.elapsed >= 0){
			return new PointF(motion.end.x + width()/2f, motion.end.y + height()/2f);
		} else {
			return center();
		}
	}
	
	public void interruptMotion() {
		if (motion != null) {
			motion.stop(false);
		}
	}
	
	public void attack( int cell ) {
		attack( cell, null );
	}
	
	public synchronized void attack( int cell, Callback callback ) {
		//공격 그림이 따로 없으면 대기 동작이 한 바퀴 돌 때까지 때리지 않으므로, 한 장만 보이고 바로 때린다
		if (attack.frames == idle.frames) attack = new Animation( 20, false ).frames( idle.frames[0] );
		animCallback = callback;
		turnTo( ch.pos, cell );
		play( attack );
	}
	
	public void operate( int cell ) {
		operate( cell, null );
	}
	
	public synchronized void operate( int cell, Callback callback ) {
		animCallback = callback;
		turnTo( ch.pos, cell );
		play( operate );
	}
	
	public void zap( int cell ) {
		zap( cell, null );
	}
	
	public synchronized void zap( int cell, Callback callback ) {
		animCallback = callback;
		turnTo( ch.pos, cell );
		play( zap );
	}
	
	public void turnTo( int from, int to ) {
		int fx = from % Dungeon.level.width();
		int tx = to % Dungeon.level.width();
		if (tx > fx) {
			flipHorizontal = false;
		} else if (tx < fx) {
			flipHorizontal = true;
		}
	}

	public void jump( int from, int to, Callback callback ) {
		float distance = Math.max( 1f, Dungeon.level.trueDistance( from, to ));
		jump( from, to, distance * 2, distance * 0.1f, callback );
	}

	public void jump( int from, int to, float height, float duration,  Callback callback ) {
		Replay.jump( this, from, to, height, duration );
		jumpCallback = callback;

		jumpTweener = new JumpTweener( this, worldToCamera( to ), height, duration );
		jumpTweener.listener = this;
		parent.add( jumpTweener );

		turnTo( from, to );
	}

	public void die() {
		Replay.death( this );
		sleeping = false;
		processStateRemoval( State.PARALYSED );
		play( die );

		hideEmo();
		
		if (health != null){
			health.killAndErase();
		}
	}
	
	public Emitter emitter() {
		Emitter emitter = GameScene.emitter();
		if (emitter != null) emitter.pos( effectArea() );
		return emitter;
	}
	
	public Emitter centerEmitter() {
		Emitter emitter = GameScene.emitter();
		if (emitter != null) emitter.pos( center() );
		return emitter;
	}
	
	public Emitter bottomEmitter() {
		Emitter emitter = GameScene.emitter();
		Visual area = effectArea();
		if (emitter != null) emitter.pos( area.x, area.y + area.height, area.width, 0 );
		return emitter;
	}
	
	public void burst( final int color, int n ) {
		if (visible) {
			Splash.at( center(), color, n );
		}
	}
	
	public void bloodBurstA( PointF from, int damage ) {
		if (visible) {
			PointF c = center();
			int n = (int)Math.min( 9 * Math.sqrt( (double)damage / ch.HT ), 9 );
			Splash.at( c, PointF.angle( from, c ), 3.1415926f / 2, blood(), n );
		}
	}

	public int blood() {
		return 0xFFBB0000;
	}
	
	public void flash() {
		ra = ba = ga = 1f;
		flashTime = FLASH_INTERVAL;
	}

	private final HashSet<State> stateAdditions = new HashSet<>();

	public void add( State state ) {
		//instant as it just changes an animation property that will get read later
		if (state == State.PARALYSED){
			paused = true;
		} else {
			synchronized (State.class) {
				stateRemovals.remove(state);
				stateAdditions.add(state);
			}
		}
	}

	private int auraColor = 0;
	private int auraRays = 0;

	//Aura needs color and ray count data too
	public void aura( int color, int nRays ){
		add(State.AURA);
		auraColor = color;
		auraRays = nRays;
	}

	protected synchronized void processStateAddition( State state ) {
		switch (state) {
			case BURNING:
				if (burning != null) burning.on = false;
				burning = emitter();
				burning.pour(FlameParticle.FACTORY, 0.06f);
				if (visible) {
					Sample.INSTANCE.play(Assets.Sounds.BURNING);
				}
				break;
			case LEVITATING:
				if (levitation != null) levitation.on = false;
				levitation = emitter();
				if (!EffectLook.classic()) {
					levitation.pos( effectArea(), 1, effectArea().height() - 5, effectArea().width() - 2, 4 );
					levitation.fillTarget = false;
				}
				levitation.pour(Speck.factory(Speck.JET), EffectLook.classic() ? 0.02f : 0.03f);
				break;
			case INVISIBLE:
				if (invisible != null) invisible.killAndErase();
				invisible = new AlphaTweener(this, 0.4f, 0.4f);
				if (parent != null) {
					parent.add(invisible);
				} else
					alpha(0.4f);
				break;
			case PARALYSED:
				paused = true;
				break;
			case FROZEN:
				if (iceBlock != null) iceBlock.killAndErase();
				iceBlock = IceBlock.freeze(this);
				break;
			case ILLUMINATED:
				if (light != null) light.putOut();
				GameScene.effect(light = new TorchHalo(this));
				break;
			case CHILLED:
				if (chilled != null) chilled.on = false;
				chilled = emitter();
				chilled.pour(SnowParticle.FACTORY, 0.1f);
				break;
			case DARKENED:
				if (darkBlock != null) darkBlock.killAndErase();
				darkBlock = DarkBlock.darken(this);
				break;
			case MARKED:
				if (marked != null) marked.on = false;
				marked = emitter();
				marked.pour(ShadowParticle.UP, 0.1f);
				break;
			case HEALING:
				if (healing != null) healing.on = false;
				healing = emitter();
				healing.pour(Speck.factory(Speck.HEALING), 0.5f);
				break;
			case SHIELDED:
				if (shield != null) shield.killAndErase();
				GameScene.effect(shield = new ShieldHalo(this));
				break;
			case HEARTS:
				if (hearts != null) hearts.on = false;
				hearts = emitter();
				hearts.pour(Speck.factory(Speck.HEART), 0.5f);
				break;
			case GLOWING:
				if (glowBlock != null) glowBlock.killAndErase();
				glowBlock = GlowBlock.lighten(this);
				break;
			case BLOOD_PULSE:
				if (bloodPulse != null) bloodPulse.killAndErase();
				bloodPulse = BloodPulse.pulse(this);
				break;
			case AURA:
				if (aura != null)   aura.killAndErase();
				float size = Math.max(bodyWidth(), bodyHeight());
				size = Math.max(size+4, 16);
				aura = new Flare(auraRays, size);
				aura.angularSpeed = 90;
				aura.color(auraColor, true);
				aura.visible = visible;

				if (parent != null) {
					aura.show(this, 0);
				}
				break;
		}
	}

	public void restrain( Restraint by, int strands ) {
		this.strands = strands;
		heldBefore = linking;
		heldBy = by;
	}

	public void release() {
		heldBy = null;
	}

	private void updateRestraint() {
		Restraint by = Extras.dungeonEffects() ? heldBy : null;
		if (restraining != null && restraining.by != by) {
			if (loosened != null) loosened.destroy();
			loosened = restraining;
			loosened.loosen();
			restraining = null;
		}
		if (by != null && restraining == null) restraining = new Restraining( this, by, heldBefore );
		if (restraining != null) {
			restraining.strands( strands );
			restraining.update();
		}
		if (loosened != null && !loosened.update()) {
			loosened.destroy();
			loosened = null;
		}
	}

	private final HashSet<State> stateRemovals = new HashSet<>();

	public void remove( State state ) {
		//instant as it just changes an animation property that will get read later
		if (state == State.PARALYSED){
			paused = false;
		} else {
			synchronized (State.class) {
				stateAdditions.remove(state);
				stateRemovals.add(state);
			}
		}
	}

	public void clearAura(){
		remove(State.AURA);
	}

	//지울 그림은 잠금을 푼 뒤에 지운다. 그리는 스레드는 그림이 든 그룹을 먼저 잡고 이 스프라이트를 잡는다
	protected void processStateRemoval( State state ) {
		Runnable erase = endState( state );
		if (erase != null) erase.run();
	}

	private synchronized Runnable endState( State state ) {
		Runnable erase = null;
		switch (state) {
			case BURNING:
				if (burning != null) {
					burning.on = false;
					burning = null;
				}
				break;
			case LEVITATING:
				if (levitation != null) {
					levitation.on = false;
					levitation = null;
				}
				break;
			case INVISIBLE:
				if (invisible != null) {
					erase = invisible::killAndErase;
					invisible = null;
				}
				alpha(1f);
				break;
			case PARALYSED:
				paused = false;
				break;
			case FROZEN:
				if (iceBlock != null) {
					erase = iceBlock::melt;
					iceBlock = null;
				}
				break;
			case ILLUMINATED:
				if (light != null) {
					light.putOut();
					light = null;
				}
				break;
			case CHILLED:
				if (chilled != null) {
					chilled.on = false;
					chilled = null;
				}
				break;
			case DARKENED:
				if (darkBlock != null) {
					erase = darkBlock::lighten;
					darkBlock = null;
				}
				break;
			case MARKED:
				if (marked != null) {
					marked.on = false;
					marked = null;
				}
				break;
			case HEALING:
				if (healing != null) {
					healing.on = false;
					healing = null;
				}
				break;
			case SHIELDED:
				if (shield != null) {
					shield.putOut();
				}
				break;
			case HEARTS:
				if (hearts != null) {
					hearts.on = false;
					hearts = null;
				}
				break;
			case GLOWING:
				if (glowBlock != null){
					erase = glowBlock::darken;
					glowBlock = null;
				}
				break;
			case BLOOD_PULSE:
				if (bloodPulse != null){
					erase = bloodPulse::fade;
					bloodPulse = null;
				}
				break;
			case AURA:
				if (aura != null) {
					erase = aura::killAndErase;
					aura = null;
				}
				break;
		}
		return erase;
	}
	
	//연기에 가려졌지만 심안 같은 효과로 보이는 캐릭터는 반투명하게 그린다
	public static final float COVER_ALPHA = 0.4f;
	private boolean coverDimmed = false;

	public void dimForCover( boolean dim ) {
		if (dim == coverDimmed) return;
		coverDimmed = dim;
		if (dim) alpha( Math.min( alpha(), COVER_ALPHA ) );
		else if (ch == null || ch.invisible <= 0) alpha( 1f );
	}

	public boolean coverDimmed() {
		return coverDimmed;
	}

	@Override
	public void update() {
		if (paused && ch != null && curAnim != null && !curAnim.looped && !finished){
			listener.onComplete(curAnim);
			finished = true;
		}
		
		super.update();
		hover();

		if (!bodyIsFrame()) followBody();
		
		if (flashTime > 0 && (flashTime -= Game.elapsed) <= 0) {
			resetColor();
		}

		synchronized (State.class) {
			for (State s : stateAdditions) {
				processStateAddition(s);
			}
			stateAdditions.clear();
			for (State s : stateRemovals) {
				processStateRemoval(s);
			}
			stateRemovals.clear();
		}

		updateRestraint();

		if (burning != null) {
			burning.visible = visible;
		}
		if (levitation != null) {
			levitation.visible = visible;
		}
		if (iceBlock != null) {
			iceBlock.visible = visible;
		}
		if (light != null) {
			light.visible = visible;
		}
		if (chilled != null) {
			chilled.visible = visible;
		}
		if (darkBlock != null) {
			darkBlock.visible = visible;
		}
		if (marked != null) {
			marked.visible = visible;
		}
		if (healing != null) {
			healing.visible = visible;
		}
		if (hearts != null) {
			hearts.visible = visible;
		}
		//shield fx updates its own visibility
		if (aura != null) {
			if (aura.parent == null) {
				aura.show(this, 0);
			}
			aura.visible = visible;
			aura.point(center());
		}
		if (glowBlock != null){
			glowBlock.visible =visible;
		}
		if (bloodPulse != null){
			bloodPulse.visible = visible;
		}

		if (sleeping) {
			showSleep();
		} else {
			hideSleep();
		}
		synchronized (EmoIcon.class) {
			if (emo != null && emo.alive) {
				emo.visible = visible;
			}
		}
	}
	
	@Override
	public void resetColor() {
		super.resetColor();
		if (invisible != null){
			alpha(0.4f);
		}
	}
	
	public void showSleep() {
		synchronized (EmoIcon.class) {
			if (!(emo instanceof EmoIcon.Sleep)) {
				if (emo != null) {
					emo.killAndErase();
				}
				emo = new EmoIcon.Sleep(this);
				emo.visible = visible;
			}
		}
		idle();
	}
	
	public void hideSleep() {
		synchronized (EmoIcon.class) {
			if (emo instanceof EmoIcon.Sleep) {
				emo.killAndErase();
				emo = null;
			}
		}
	}
	
	public void showAlert() {
		synchronized (EmoIcon.class) {
			if (!(emo instanceof EmoIcon.Alert)) {
				if (emo != null) {
					emo.killAndErase();
				}
				emo = new EmoIcon.Alert(this);
				emo.visible = visible;
			}
		}
	}
	
	public void hideAlert() {
		synchronized (EmoIcon.class) {
			if (emo instanceof EmoIcon.Alert) {
				emo.killAndErase();
				emo = null;
			}
		}
	}

	public void showInvestigate() {
		synchronized (EmoIcon.class) {
			if (!(emo instanceof EmoIcon.Investigate)) {
				if (emo != null) {
					emo.killAndErase();
				}
				emo = new EmoIcon.Investigate(this);
				emo.visible = visible;
			}
		}
	}

	public void hideInvestigate() {
		synchronized (EmoIcon.class) {
			if (emo instanceof EmoIcon.Investigate) {
				emo.killAndErase();
				emo = null;
			}
		}
	}
	
	public void showLost() {
		synchronized (EmoIcon.class) {
			if (!(emo instanceof EmoIcon.Lost)) {
				if (emo != null) {
					emo.killAndErase();
				}
				emo = new EmoIcon.Lost(this);
				emo.visible = visible;
			}
		}
	}
	
	public void hideLost() {
		synchronized (EmoIcon.class) {
			if (emo instanceof EmoIcon.Lost) {
				emo.killAndErase();
				emo = null;
			}
		}
	}

	public void hideEmo(){
		synchronized (EmoIcon.class) {
			if (emo != null) {
				emo.killAndErase();
				emo = null;
			}
		}
	}
	
	@Override
	public void kill() {
		super.kill();
		
		hideEmo();
		
		for( State s : State.values()){
			processStateRemoval(s);
		}
		
		if (health != null){
			health.killAndErase();
		}
	}

	private float[] shadowMatrix = new float[16];

	private static final float HOVER_HEIGHT = 3f;
	private static final float HOVER_SWAY = 1f;
	private static final float HOVER_SPEED = 2.5f;
	private static final float RISE_TIME = 0.25f;
	//한 픽셀 뜰 때마다 그림자가 줄어드는 비율
	private static final float SHADOW_SHRINK = 0.1f;

	private float hoverTime = 0;
	//0이면 땅에 있고 1이면 다 떠올랐다
	private float aloft = 0;

	//공중에 떠서 천천히 오르내리는지. 날개로 나는 몬스터는 제 그림에 나는 동작이 있어 치지 않는다
	protected boolean hovers() {
		return levitation != null;
	}

	private void hover() {
		hoverTime += Game.elapsed;
		float step = Game.elapsed / RISE_TIME;
		aloft = hovers() ? Math.min( 1, aloft + step ) : Math.max( 0, aloft - step );
	}

	//자리(y)는 그대로 두고 그릴 때만 올린다. 자리로 칸과 이동을 재는 곳이 많다
	@Override
	protected void updateMatrix() {
		if (aloft == 0) {
			placeShadow();
			return;
		}
		float raise = aloft * (HOVER_HEIGHT + HOVER_SWAY * (float) Math.sin( hoverTime * HOVER_SPEED ));
		float shrink = 1 - SHADOW_SHRINK * raise;
		float width = shadowWidth, height = shadowHeight, offset = shadowOffset;
		shadowOffset += raise - this.height * height * (1 - shrink) / 2;
		shadowWidth *= shrink;
		shadowHeight *= shrink;
		y -= raise;
		placeShadow();
		y += raise;
		shadowWidth = width;
		shadowHeight = height;
		shadowOffset = offset;
	}

	private void placeShadow() {
		super.updateMatrix();
		Matrix.copy(matrix, shadowMatrix);
		Matrix.translate(shadowMatrix,
				(width * (1f - shadowWidth)) / 2f,
				(height * (1f - shadowHeight)) + shadowOffset);
		Matrix.scale(shadowMatrix, shadowWidth, shadowHeight);
	}

	@Override
	public void draw() {
		if (texture == null || (!dirty && buffer == null))
			return;

		if (renderShadow) {
			if (dirty) {
				((Buffer)verticesBuffer).position(0);
				verticesBuffer.put(vertices);
				if (buffer == null)
					buffer = new Vertexbuffer(verticesBuffer);
				else
					buffer.updateVertices(verticesBuffer);
				dirty = false;
			}

			NoosaScript script = script();

			texture.bind();

			script.camera(camera());

			updateMatrix();

			script.uModel.valueM4(shadowMatrix);
			script.lighting(
					0, 0, 0, am * .6f,
					0, 0, 0, aa * .6f);

			script.drawQuad(buffer);
		}

		if (restraining != null && heldBy == restraining.by) restraining.follow();
		if (loosened != null) loosened.draw( false );
		if (restraining != null) restraining.draw( false );

		if (restraining != null && restraining.numbsLegs())   restraining.drawNumb();
		else if (loosened != null && loosened.numbsLegs())    loosened.drawNumb();
		else                                                  super.draw();

		if (loosened != null) loosened.draw( true );
		if (restraining != null) restraining.draw( true );
	}

	@Override
	public void onComplete( Tweener tweener ) {
		if (tweener == jumpTweener) {

			if (visible && Dungeon.level.water[ch.pos] && !ch.flying) {
				GameScene.ripple( ch.pos );
			}
			if (jumpCallback != null) {
				jumpCallback.call();
			}
			GameScene.sortMobSprites();

		} else if (tweener == motion) {

			synchronized (this) {
				isMoving = false;

				motion.killAndErase();
				motion = null;
				if (ch != null) ch.onMotionComplete();

				GameScene.sortMobSprites();
				notifyAll();
			}

		}
	}

	@Override
	public synchronized void onComplete( Animation anim ) {
		
		if (animCallback != null) {
			Callback executing = animCallback;
			animCallback = null;
			executing.call();
		} else {
			
			if (anim == attack) {
				
				idle();
				ch.onAttackComplete();
				
			} else if (anim == operate) {
				
				idle();
				ch.onOperateComplete();
				
			}
			
		}
	}

	private static class JumpTweener extends Tweener {

		public CharSprite visual;

		public PointF start;
		public PointF end;

		public float height;

		public JumpTweener( CharSprite visual, PointF pos, float height, float time ) {
			super( visual, time );

			this.visual = visual;
			start = visual.point();
			end = pos;

			this.height = height;
		}

		@Override
		protected void updateValues( float progress ) {
			float hVal = -height * 4 * progress * (1 - progress);
			visual.point( PointF.inter( start, end, progress ).offset( 0, hVal ) );
			visual.shadowOffset = 0.25f - hVal*0.8f;
		}
	}
}
