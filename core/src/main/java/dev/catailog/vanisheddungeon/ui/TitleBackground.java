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

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Chrome;
import com.watabou.glwrap.Blending;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Random;
import com.watabou.utils.RectF;

import java.util.ArrayList;

//TODO still a couple of refinements here:
// now that all assets have 2x layers there's a lot of copypasta, surely logic can be shared in more places
// asset picking isn't ideal, more sophisticated algorithm should help with this
// back layers are dark, which works well on desktop but may be hard to see on mobile
public class TitleBackground extends Component {

	public static float SCROLL_SPEED	= 15f;

	private float density = 1f;

	//Arch back layer
	private static final TextureFilm ARCH_FILM = new TextureFilm(Assets.Splashes.Title.ARCHS, 333, 100);
	private static Group archLayer;
	private static ArrayList<Image> archs;

	private static final float RUNE_GLOW_MAX = 0.5f;
	private static final float RUNE_GLOW_SPEED = 0.8f;

	private static class RuneArch extends Image {

		private final Image glow = new Image(Assets.Splashes.Title.ARCHS_GLOW);
		private float phase = Random.Float(0, 2 * (float)Math.PI);
		private float time = 0;

		//화면을 다시 만들어도 빛나던 박자가 끊기지 않게 이어받는다
		void continueGlow(Image old){
			if (old instanceof RuneArch){
				phase = ((RuneArch) old).phase;
				time = ((RuneArch) old).time;
			}
		}

		public RuneArch(){
			super(Assets.Splashes.Title.ARCHS);
			int[] border = Chrome.borderColors();
			if (border != null) glow.tint( border[1], 0.85f );
		}

		@Override
		public void frame(RectF frame) {
			super.frame(frame);
			//glow 시트는 arch 시트와 같은 레이아웃. 상위 생성자가 첫 프레임을 지정하는 동안은 null
			if (glow != null) glow.frame(frame);
		}

		@Override
		public void update() {
			super.update();
			time += Game.elapsed;
		}

		@Override
		public void draw() {
			super.draw();
			glow.am = RUNE_GLOW_MAX * Math.max(0f, (float)Math.sin(time * RUNE_GLOW_SPEED + phase));
			if (glow.am <= 0) return;
			glow.x = x;
			glow.y = y;
			glow.angle = angle;
			glow.scale.set(scale);
			glow.origin.set(origin);
			glow.camera = camera();
			Blending.setLightMode();
			glow.draw();
			Blending.setNormalMode();
		}

		@Override
		public void destroy() {
			super.destroy();
			//glow는 씬 멤버가 아니라서 여기서 vertex buffer를 해제함
			glow.destroy();
		}
	}

	//Cluster far layer
	private static TextureFilm CLUSTER_FILM = new TextureFilm(Assets.Splashes.Title.BACK_CLUSTERS, 450, 250);
	private static ArrayList<Image> clusters;
	private static Group clusterLayer;

	private static ArrayList<Image> clustersFar;
	private static Group clustersFarLayer;

	private static boolean wasLandscape;
	private static float oldBaseScale = 1;
	private static float oldWidth = 0;

	public static void reset(){
		archs = null;
		clusters = null;
		clustersFar = null;
	}

	public TitleBackground(int width, int height){
		super();
		x = y = 0;
		this.width = width;
		this.height = height;
		setupObjects();
	}

	protected void setupObjects() {

		boolean landscape = width > height;

		float scale = height / 450f;

		//we reset in this case as scale changes
		if (archs != null && (landscape != wasLandscape)){
			archs = null;
			clustersFar = null;
			clusters = null;
		}
		wasLandscape = landscape;

		archLayer = new Group();
		if (archs == null) {
			archs = new ArrayList<>();
		} else {
			convertArchLayer(archs, archLayer, scale);
		}
		add(archLayer);

		Image darkness = new Image(TextureCache.createGradient(0x00000000, 0x11000000, 0x22000000, 0x33000000, 0x44000000, 0x88000000));
		darkness.angle = 90;
		darkness.x = width;
		darkness.scale.x = height/6f;
		darkness.scale.y = width;
		add(darkness);

		if (!landscape){
			scale /= 1.5f;
			oldBaseScale /= 1.5f;
		}

		density = width / (800f * scale);
		density = (density+0.5f)/1.5f; //pull density 33% of the way toward 1 if it is beyond it

		clustersFarLayer = new Group();
		if (clustersFar == null) {
			clustersFar = new ArrayList<>();
		} else {
			convertFloatingLayer(clustersFar, clustersFarLayer, scale, oldWidth);
		}
		add(clustersFarLayer);

		clusterLayer = new Group();
		if (clusters == null) {
			clusters = new ArrayList<>();
		} else {
			convertFloatingLayer(clusters, clusterLayer, scale, oldWidth);
		}
		add(clusterLayer);

		oldWidth = width/scale;
		if (!landscape){
			scale *= 1.5f;
		}
		oldBaseScale = scale;

	}

	protected Image convertImage(Image newImg, Image oldImg, float newBaseScale){
		newImg.frame(oldImg.frame());
		float oldScale = oldImg.scale.x / oldBaseScale;
		newImg.scale.set(newBaseScale*oldScale);
		newImg.brightness(oldImg.rm);
		float scaleDiff = newImg.scale.y / oldImg.scale.y;
		newImg.x = oldImg.x * scaleDiff;
		newImg.y = oldImg.y * scaleDiff;
		newImg.angle = oldImg.angle;
		return newImg;
	}

	protected void convertArchLayer(ArrayList<Image> layerList, Group layerGroup, float newBaseScale){
		ArrayList<Image> oldImages = new ArrayList<>(layerList);
		layerList.clear();
		for (int i = 0; i < oldImages.size(); i++){
			Image oldArch = oldImages.get(i);
			RuneArch converted = new RuneArch();
			converted.continueGlow(oldArch);
			Image newArch = convertImage(converted, oldArch, newBaseScale);
			layerList.add(newArch);
			layerGroup.add(newArch);
			//if we're at the end of a row and haven't hit the end yet, add more archs!
			while (newArch.x+newArch.width() < width
					&& (i == oldImages.size()-1 || oldImages.get(i+1).y != oldArch.y)){
				Image extraArch = new RuneArch();
				extraArch.frame(getArchFrame());
				extraArch.scale.set(newBaseScale);
				extraArch.x = newArch.x + newArch.width();
				extraArch.x -= 9 * newArch.scale.x; //still want to inset here
				extraArch.y = newArch.y; //y inset already done
				layerList.add(extraArch);
				layerGroup.add(extraArch);
				newArch = extraArch;
			}
		}
	}

	protected void convertFloatingLayer(ArrayList<Image> layerList, Group layerGroup, float newBaseScale, float oldWidth){
		ArrayList<Image> oldImages = new ArrayList<>(layerList);
		layerList.clear();

		float xShift = (width()/newBaseScale)/oldWidth;
		for (int i = 0; i < oldImages.size(); i++){
			Image oldImage = oldImages.get(i);
			//화면을 다시 만들 때 바뀐 창 테두리 색을 따르도록 그림을 새로 고른다. 이 층은 모두 같은 그림이다
			Image newImage = convertImage(new Image(Chrome.themed(Assets.Splashes.Title.BACK_CLUSTERS)), oldImage, newBaseScale);
			if (newImage.x > 0) {
				newImage.x *= xShift;
			}
			layerList.add(newImage);
			layerGroup.add(newImage);
		}
	}

	ArrayList<Image> toMove = new ArrayList<>();

	@Override
	public synchronized void update() {
		super.update();

		float scale = height / 450f;
		float shift = Game.elapsed * SCROLL_SPEED * scale;

		if (width <= height){
			shift /= 1.5f;
		}
		updateArchLayer(scale, shift);
		if (width <= height){
			scale /= 1.5f;
		}
		shift *= 1.33f;
		updateClusterFarLayer(scale, shift);
		shift *= 1.5f;
		updateClusterLayer(scale, shift);

	}

	//*** Arch layer logic ***

	private static final float[] INIT_ARCH_CHANCES = {5, 5, 2, 2, 2, 2};
	private static float[] arch_chances = INIT_ARCH_CHANCES.clone();

	public RectF getArchFrame(){

		int tile = Random.chances(arch_chances);
		if (tile == -1){
			arch_chances = INIT_ARCH_CHANCES.clone();
			tile = Random.chances(arch_chances);
		}
		arch_chances[tile]--;

		return ARCH_FILM.get(tile);
	}

	private void updateArchLayer(float scale, float shift){
		float bottom = 0;

		//pass over existing archs, raise them
		for (Image arch : archs){
			arch.y -= shift;
			if (arch.y + arch.height() < 0){
				toMove.add(arch);
			} else if (arch.y + arch.height() > bottom){
				bottom = arch.y + arch.height();
			}
		}

		//move any archs that scrolled off camera to the bottom
		if (!toMove.isEmpty()){
			//we know it'll be one row
			for (Image arch : toMove){
				arch.frame(getArchFrame());
				arch.y = bottom - 5*scale;
			}
			bottom += 100*scale; //arch height
			toMove.clear();
		}

		//if we aren't low enough, add more arch layers
		while (bottom < height){
			float left = -5 + (-33.334f * Random.Int(1, 9) * scale);
			while (left < width){
				Image arch = new RuneArch();
				arch.frame(getArchFrame());
				arch.scale.set(scale);
				arch.x = left;
				arch.y = bottom - 5*scale;
				archLayer.add(arch);
				archs.add(arch);
				left += arch.width() - (9 * scale);
			}
			bottom += 100*scale; //arch height
		}

	}

	//*** Cluster layer logic ***

	private static final float[] INIT_CLUSTER_CHANCES = {2, 2};
	private static float[] cluster_chances = INIT_CLUSTER_CHANCES.clone();

	public RectF getClusterFrame(){

		int tile = Random.chances(cluster_chances);
		if (tile == -1){
			cluster_chances = INIT_CLUSTER_CHANCES.clone();
			tile = Random.chances(cluster_chances);
		}
		cluster_chances[tile]--;

		return CLUSTER_FILM.get(tile);
	}

	private void updateClusterFarLayer(float scale, float shift){
		float bottom = 0;
		float lastX = 0;

		for (Image cluster : clustersFar){
			cluster.y -= shift;
			if (cluster.y + cluster.height() < -20){
				toMove.add(cluster);
			} else if (cluster.y + cluster.height() > bottom){
				bottom = cluster.y + cluster.height();
				lastX = cluster.x;
			}
		}

		if (!toMove.isEmpty()){
			for (Image cluster : toMove){
				cluster.frame(getClusterFrame());
				float flex = 0;
				do {
					cluster.x = Random.Float(-cluster.width()/3f, width - 2*cluster.width()/3f);
					flex += 1;
				} while (Math.abs(cluster.x - lastX) < density*(cluster.width()/2f - flex));
				cluster.y = bottom - cluster.height() + Random.Float(cluster.height()/2f, cluster.height())/density;
				cluster.angle = Random.Float(-20, 20);
				bottom = cluster.y + cluster.height();
				lastX = cluster.x;
			}
			toMove.clear();
		}

		//clusters are 250 tall, add a bit for safety
		float padding = 300 - (300/2f / density);
		while (bottom < (height + padding)){
			Image cluster = new Image(Chrome.themed(Assets.Splashes.Title.BACK_CLUSTERS));
			cluster.frame(getClusterFrame());
			cluster.scale.set(scale * 0.5f);

			float flex = 0;
			do {
				cluster.x = Random.Float(-cluster.width()/3f, width - 2*cluster.width()/3f);
				flex += 1;
			} while (Math.abs(cluster.x - lastX) < density*(cluster.width()/2f - flex));
			cluster.y = bottom - cluster.height() + Random.Float(cluster.height()/2f, cluster.height())/density;
			cluster.angle = Random.Float(-20, 20);

			cluster.brightness(0.5f);

			clustersFar.add(cluster);
			clustersFarLayer.add(cluster);

			bottom = cluster.y + cluster.height();
			lastX = cluster.x;
		}
	}

	private void updateClusterLayer(float scale, float shift){
		float bottom = 0;
		float lastX = 0;

		for (Image cluster : clusters){
			cluster.y -= shift;
			if (cluster.y + cluster.height() < -20){
				toMove.add(cluster);
			} else if (cluster.y + cluster.height() > bottom){
				bottom = cluster.y + cluster.height();
				lastX = cluster.x;
			}
		}

		if (!toMove.isEmpty()){
			for (Image cluster : toMove){
				cluster.frame(getClusterFrame());
				float flex = 0;
				do {
					cluster.x = Random.Float(-cluster.width()/3f, width - 2*cluster.width()/3f);
					flex += 1;
				} while (Math.abs(cluster.x - lastX) < density*(cluster.width()/2f - flex));
				cluster.y = bottom - cluster.height() + Random.Float(cluster.height()/2f, cluster.height())/density;
				cluster.angle = Random.Float(-20, 20);
				bottom = cluster.y + cluster.height();
				lastX = cluster.x;
			}
			toMove.clear();
		}

		//clusters are 250 tall, add a bit for safety
		float padding = 300 - (300/2f / density);
		while (bottom < (height + padding)){
			Image cluster = new Image(Chrome.themed(Assets.Splashes.Title.BACK_CLUSTERS));
			cluster.frame(getClusterFrame());
			cluster.scale.set(scale);

			float flex = 0;
			do {
				cluster.x = Random.Float(-cluster.width()/3f, width - 2*cluster.width()/3f);
				flex += 1;
			} while (Math.abs(cluster.x - lastX) < density*(cluster.width()/2f - flex));
			cluster.y = bottom - cluster.height() + Random.Float(cluster.height()/2f, cluster.height())/density;
			cluster.angle = Random.Float(-20, 20);

			cluster.brightness(0.75f);

			clusters.add(cluster);
			clusterLayer.add(cluster);

			bottom = cluster.y + cluster.height();
			lastX = cluster.x;
		}
	}

}
