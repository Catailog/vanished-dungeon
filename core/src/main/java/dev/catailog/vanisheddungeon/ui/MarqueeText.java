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

package dev.catailog.vanisheddungeon.ui;

import dev.catailog.vanisheddungeon.scenes.PixelScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.RenderedText;
import com.watabou.noosa.ui.Component;

//칸보다 긴 한 줄 글은 먼저 글자 크기를 한 단계 줄이고, 그래도 넘치면 칸 밖을 잘라 내고 천천히 옆으로 흘려
//끝까지 보여 준다. 끝에서 잠깐 멈춘 뒤 다 흐려졌다가 처음 자리에서 다시 나타난다. 칸에 들어가는 글은 그대로 그린다
public class MarqueeText extends Component {

	private static final float SPEED = 12f;
	private static final float HOLD = 1.5f;
	private static final float FADE_TIME = 0.4f;

	//숨은 글이 남은 쪽 끝만 이 폭만큼 흐리게 그린다. 폭을 조각으로 나눠 바깥 조각일수록 옅게 그린다
	private static final float EDGE = 2f;
	private static final int EDGE_SLICES = 4;

	//글의 폭은 놓인 자리에 따라 소수점 끝자리가 달라진다. 이만큼은 넘친 것으로 치지 않는다
	private static final float SLACK = 0.1f;

	private enum Phase { HOLD_START, FORWARD, HOLD_END, FADE_OUT, FADE_IN }

	//본래 크기와 한 단계 작은 크기를 함께 들고 있다가 칸에 맞는 쪽을 쓴다
	private final RenderedTextBlock full;
	private final RenderedTextBlock small;
	private RenderedTextBlock block;

	private Phase phase = Phase.HOLD_START;
	private float timer;
	private float offset;
	private float fade = 1f;

	public MarqueeText( int size ){
		super();
		full = PixelScene.renderTextBlock( size );
		add( full );
		small = PixelScene.renderTextBlock( size - 1 );
		add( small );
		block = full;
	}

	//폭이 room인 자리에 놓는 한 줄
	public static MarqueeText line( String value, int size, float room ){
		MarqueeText line = new MarqueeText( size );
		line.text( value );
		line.fit( room );
		return line;
	}

	public void text( String value ){
		full.text( value );
		small.text( value );
		height = full.height();
		restart();
	}

	public String text(){
		return full.text();
	}

	public void hardlight( int color ){
		full.hardlight( color );
		small.hardlight( color );
	}

	public void resetColor(){
		full.resetColor();
		small.resetColor();
	}

	public void alpha( float value ){
		full.alpha( value );
		small.alpha( value );
	}

	void lookLike( RenderedTextBlock other ){
		full.lookLike( other );
		small.lookLike( other );
	}

	//_로 감싼 글자를 이 색으로 그린다
	public void highlight( int color ){
		full.setHightlighting( true, color );
		small.setHightlighting( true, color );
		height = full.height();
		layout();
	}

	public float contentWidth(){
		return full.width();
	}

	//폭이 room인 칸에 넣었을 때 보이는 글의 폭
	public float shownWidth( float room ){
		if (fits( room )) return full.width();
		return Math.min( small.width(), room );
	}

	//크기를 폭이 room인 칸에서 보이는 글에 맞춘다
	public void fit( float room ){
		room = Math.max( 0, room );
		width = shownWidth( room );
		height = fits( room ) ? full.height() : small.height();
		layout();
	}

	private boolean fits( float room ){
		return full.width() <= room + SLACK;
	}

	private float overflow(){
		float over = block.width() - width;
		return over <= SLACK ? 0 : over;
	}

	private void restart(){
		phase = Phase.HOLD_START;
		timer = 0;
		offset = 0;
		fade = 1f;
		layout();
	}

	private void next( Phase value ){
		phase = value;
		timer = 0;
	}

	@Override
	protected void layout() {
		super.layout();
		RenderedTextBlock shown = fits( width ) ? full : small;
		if (shown != block){
			block = shown;
			offset = 0;
			phase = Phase.HOLD_START;
			timer = 0;
		}
		full.visible = block == full;
		small.visible = block == small;
		block.setPos( x - offset, y + (height - block.height()) / 2f );
	}

	//누를 수 없는 단추(active가 false)는 update가 불리지 않으므로 그릴 때마다 흘린다
	private void flow() {
		float overflow = overflow();
		if (overflow <= 0){
			if (offset != 0 || fade != 1f) restart();
			return;
		}

		float was = offset;
		timer += Game.elapsed;
		switch (phase){
			case HOLD_START:
				if (timer >= HOLD) next( Phase.FORWARD );
				break;
			case FORWARD:
				offset = Math.min( overflow, offset + SPEED * Game.elapsed );
				if (offset >= overflow) next( Phase.HOLD_END );
				break;
			case HOLD_END:
				if (timer >= HOLD) next( Phase.FADE_OUT );
				break;
			case FADE_OUT:
				fade = Math.max( 0, 1f - timer / FADE_TIME );
				if (fade <= 0){
					offset = 0;
					next( Phase.FADE_IN );
				}
				break;
			case FADE_IN:
				fade = Math.min( 1f, timer / FADE_TIME );
				if (fade >= 1f) next( Phase.HOLD_START );
				break;
		}
		if (offset != was) layout();
	}

	@Override
	public void draw() {
		flow();
		float overflow = overflow();
		if (overflow <= 0){
			super.draw();
			return;
		}

		float left = x;
		float right = x + width;
		//흘러가기 시작하거나 끝에 닿을 때 흐린 폭이 갑자기 생기지 않게, 숨은 글이 남은 만큼만 흐린다
		float leftEdge = Math.min( EDGE, offset );
		float rightEdge = Math.min( EDGE, overflow - offset );

		drawClipped( left + leftEdge, right - rightEdge, 1f );
		for (int i = 0; i < EDGE_SLICES; i++){
			float alpha = (i + 0.5f) / EDGE_SLICES;
			if (leftEdge > 0){
				drawClipped( left + leftEdge * i / EDGE_SLICES, left + leftEdge * (i + 1) / EDGE_SLICES, alpha );
			}
			if (rightEdge > 0){
				drawClipped( right - rightEdge * (i + 1) / EDGE_SLICES, right - rightEdge * i / EDGE_SLICES, alpha );
			}
		}
	}

	private void drawClipped( float from, float to, float alpha ){
		if (to <= from) return;
		for (RenderedText word : block.words){
			if (!word.visible) continue;
			float am = word.am;
			word.am = am * alpha * fade;
			word.clipX( from, to );
			word.draw();
			word.resetClip();
			word.am = am;
		}
	}
}
