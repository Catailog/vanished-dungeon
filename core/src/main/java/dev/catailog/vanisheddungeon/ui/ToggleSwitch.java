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

import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.scenes.PixelScene;

public abstract class ToggleSwitch extends Button {

	private static final int TRACK_WIDTH  = 22;
	private static final int TRACK_HEIGHT = 12;
	private static final int KNOB_SIZE    = 8;
	private static final int LABEL_GAP    = 3;

	private static final int FRAME_COLOR  = 0xFF6E7378;
	private static final int KNOB_OFF     = 0xFF6E7378;
	private static final int KNOB_ON      = 0xFF62B0C6;

	//안쪽 사각형이 끝에서 끝까지 가는 데 걸리는 초
	private static final float SLIDE_TIME = 0.12f;

	private RenderedTextBlock onLabel;
	private RenderedTextBlock offLabel;
	private ColorBlock[] frame;
	private ColorBlock knob;

	private boolean on;
	//0이면 왼쪽(꺼짐), 1이면 오른쪽(켜짐)
	private float knobPos;

	public ToggleSwitch( String onText, String offText, int size, boolean on ) {
		super();
		onLabel = PixelScene.renderTextBlock( onText, size );
		offLabel = PixelScene.renderTextBlock( offText, size );
		add( onLabel );
		add( offLabel );
		this.on = on;
		knobPos = on ? 1 : 0;
		showState();
	}

	@Override
	protected void createChildren() {
		super.createChildren();
		frame = new ColorBlock[4];
		for (int i = 0; i < frame.length; i++) {
			frame[i] = new ColorBlock( 1, 1, FRAME_COLOR );
			add( frame[i] );
		}
		knob = new ColorBlock( KNOB_SIZE, KNOB_SIZE, KNOB_OFF );
		add( knob );
	}

	public boolean isOn() {
		return on;
	}

	public boolean settled() {
		return knobPos == (on ? 1 : 0);
	}

	//켜짐과 꺼짐 중 긴 글에 맞춰서, 상태가 바뀌어도 스위치 자리가 움직이지 않음
	public float reqWidth() {
		return Math.max( onLabel.width(), offLabel.width() ) + LABEL_GAP + TRACK_WIDTH;
	}

	protected abstract void onToggle( boolean on );

	@Override
	protected void onPointerDown() {
		Sample.INSTANCE.play( Assets.Sounds.CLICK );
	}

	@Override
	protected void onClick() {
		on = !on;
		showState();
		onToggle( on );
	}

	private void showState() {
		onLabel.visible = on;
		offLabel.visible = !on;
		knob.color( on ? KNOB_ON : KNOB_OFF );
	}

	@Override
	public void update() {
		super.update();
		float target = on ? 1 : 0;
		if (knobPos != target) {
			float step = Game.elapsed / SLIDE_TIME;
			knobPos = on ? Math.min( 1, knobPos + step ) : Math.max( 0, knobPos - step );
			placeKnob();
		}
	}

	@Override
	protected void layout() {
		super.layout();

		if (onLabel == null) return;

		float trackX = x + width - TRACK_WIDTH;
		float labelRight = trackX - LABEL_GAP;
		for (RenderedTextBlock label : new RenderedTextBlock[]{ onLabel, offLabel }) {
			label.setPos( labelRight - label.width(), y + (height - label.height()) / 2f );
			PixelScene.align( label );
		}

		float trackY = (int) (y + (height - TRACK_HEIGHT) / 2f);
		trackX = (int) trackX;
		frame[0].size( TRACK_WIDTH, 1 );
		frame[0].x = trackX;
		frame[0].y = trackY;
		frame[1].size( TRACK_WIDTH, 1 );
		frame[1].x = trackX;
		frame[1].y = trackY + TRACK_HEIGHT - 1;
		frame[2].size( 1, TRACK_HEIGHT );
		frame[2].x = trackX;
		frame[2].y = trackY;
		frame[3].size( 1, TRACK_HEIGHT );
		frame[3].x = trackX + TRACK_WIDTH - 1;
		frame[3].y = trackY;

		placeKnob();
	}

	private void placeKnob() {
		if (frame == null) return;
		int inset = (TRACK_HEIGHT - KNOB_SIZE) / 2;
		int travel = TRACK_WIDTH - KNOB_SIZE - 2 * inset;
		knob.x = frame[0].x + inset + Math.round( travel * knobPos );
		knob.y = frame[0].y + inset;
	}
}
