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

package dev.catailog.vanisheddungeon.services.purchases;

import android.app.Activity;

import com.android.billingclient.api.AcknowledgePurchaseParams;
import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingClientStateListener;
import com.android.billingclient.api.BillingFlowParams;
import com.android.billingclient.api.BillingResult;
import com.android.billingclient.api.PendingPurchasesParams;
import com.android.billingclient.api.ProductDetails;
import com.android.billingclient.api.Purchase;
import com.android.billingclient.api.PurchasesUpdatedListener;
import com.android.billingclient.api.QueryProductDetailsParams;
import com.android.billingclient.api.QueryPurchasesParams;
import com.badlogic.gdx.Gdx;
import com.watabou.noosa.Game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PlayPurchases extends PurchaseService implements PurchasesUpdatedListener {

	//Play Console에 만든 인앱 상품 ID와 같아야 한다. 한 번 만든 ID는 바꿀 수 없다. 순서가 훈장 번호다
	private static final String[] PRODUCT_IDS = { "medal_starlight", "medal_prism", "medal_expedition" };

	private final StoreLink<BillingClient> link = new StoreLink<BillingClient>() {
		@Override
		protected BillingClient create() {
			return BillingClient.newBuilder( ((Activity) Gdx.app).getApplicationContext() )
					.setListener( PlayPurchases.this )
					.enablePendingPurchases( PendingPurchasesParams.newBuilder().enableOneTimeProducts().build() )
					.build();
		}

		@Override
		protected void connect( BillingClient client ) {
			client.startConnection( new BillingClientStateListener() {
				@Override
				public void onBillingSetupFinished( BillingResult result ) {
					if (result.getResponseCode() == BillingClient.BillingResponseCode.OK) ready( client );
					else                                                                  lost( client );
				}

				@Override
				public void onBillingServiceDisconnected() {
					lost( client );
				}
			} );
		}

		@Override
		protected void close( BillingClient client ) {
			client.endConnection();
		}
	};

	private final ProductDetails[] details = new ProductDetails[TOKENS];
	private int requested;
	private Callback purchaseCallback;

	@Override
	public boolean supportsPurchases() {
		return true;
	}

	@Override
	public boolean includedWithGame() {
		return false;
	}

	@Override
	public synchronized String price( int token ) {
		ProductDetails d = details[token];
		if (d == null || d.getOneTimePurchaseOfferDetails() == null) return null;
		return d.getOneTimePurchaseOfferDetails().getFormattedPrice();
	}

	@Override
	public void refreshOwnership( Callback callback ) {
		whenConnected( client -> {
			loadDetails( client );
			client.queryPurchasesAsync(
					QueryPurchasesParams.newBuilder().setProductType( BillingClient.ProductType.INAPP ).build(),
					( result, purchases ) -> {
						if (result.getResponseCode() != BillingClient.BillingResponseCode.OK) {
							callback.onFailed();
						} else {
							callback.onResult( handle( client, purchases ) );
						}
					} );
		}, callback );
	}

	@Override
	public void purchase( int token, Callback callback ) {
		whenConnected( client -> {
			ProductDetails product;
			synchronized (this) {
				product = details[token];
				purchaseCallback = callback;
				requested = token;
			}
			if (product == null) {
				loadDetails( client );
				callback.onFailed();
				return;
			}
			Activity activity = (Activity) Gdx.app;
			BillingFlowParams flow = BillingFlowParams.newBuilder()
					.setProductDetailsParamsList( Collections.singletonList(
							BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails( product ).build() ) )
					.build();
			activity.runOnUiThread( () -> {
				BillingResult result = client.launchBillingFlow( activity, flow );
				if (result.getResponseCode() != BillingClient.BillingResponseCode.OK) {
					finishPurchase( null );
				}
			} );
		}, callback );
	}

	@Override
	public void onPurchasesUpdated( BillingResult result, List<Purchase> purchases ) {
		if (result.getResponseCode() == BillingClient.BillingResponseCode.OK) {
			finishPurchase( handle( link.connected(), purchases ) );
		} else if (result.getResponseCode() == BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED) {
			int token;
			synchronized (this) {
				token = requested;
			}
			finishPurchase( 1 << token );
		} else if (result.getResponseCode() == BillingClient.BillingResponseCode.USER_CANCELED) {
			//플레이어가 결제 창을 닫은 것은 실패가 아니므로 아무것도 알리지 않는다
			synchronized (this) {
				purchaseCallback = null;
			}
		} else {
			finishPurchase( null );
		}
	}

	private void finishPurchase( Integer tokens ) {
		Callback callback;
		synchronized (this) {
			callback = purchaseCallback;
			purchaseCallback = null;
		}
		if (callback == null) return;
		if (tokens == null) callback.onFailed();
		else                callback.onResult( tokens );
	}

	//결제가 끝난 구매는 3일 안에 확인(acknowledge)하지 않으면 Google이 환불한다.
	//결제 대기 중인 구매는 아직 가진 것이 아니다.
	//연결이 끊겨 client가 없으면 확인은 다음에 구매 내역을 불러올 때 한다
	private int handle( BillingClient client, List<Purchase> purchases ) {
		int owned = 0;
		if (purchases == null) return 0;
		for (Purchase p : purchases) {
			if (p.getPurchaseState() != Purchase.PurchaseState.PURCHASED) continue;
			int tokens = 0;
			for (int i = 0; i < PRODUCT_IDS.length; i++) {
				if (p.getProducts().contains( PRODUCT_IDS[i] )) tokens |= 1 << i;
			}
			if (tokens == 0) continue;
			owned |= tokens;
			if (client != null && !p.isAcknowledged()) {
				client.acknowledgePurchase(
						AcknowledgePurchaseParams.newBuilder().setPurchaseToken( p.getPurchaseToken() ).build(),
						r -> {} );
			}
		}
		return owned;
	}

	private void loadDetails( BillingClient client ) {
		ArrayList<QueryProductDetailsParams.Product> products = new ArrayList<>();
		for (String id : PRODUCT_IDS) {
			products.add( QueryProductDetailsParams.Product.newBuilder()
					.setProductId( id )
					.setProductType( BillingClient.ProductType.INAPP )
					.build() );
		}
		QueryProductDetailsParams params = QueryProductDetailsParams.newBuilder().setProductList( products ).build();
		client.queryProductDetailsAsync( params, ( result, found ) -> {
			if (result.getResponseCode() != BillingClient.BillingResponseCode.OK) return;
			for (ProductDetails d : found.getProductDetailsList()) {
				for (int i = 0; i < PRODUCT_IDS.length; i++) {
					if (PRODUCT_IDS[i].equals( d.getProductId() )) {
						synchronized (PlayPurchases.this) {
							details[i] = d;
						}
					}
				}
			}
		} );
	}

	//결제는 게임에 꼭 있어야 하는 것이 아니다. 스토어 쪽 오류는 기록만 남기고 실패로 넘긴다
	private void whenConnected( StoreLink.Task<BillingClient> task, Callback onFail ) {
		link.run( client -> {
			try {
				task.run( client );
			} catch (RuntimeException e) {
				Game.reportException( e );
				onFail.onFailed();
			}
		}, onFail::onFailed );
	}

}
