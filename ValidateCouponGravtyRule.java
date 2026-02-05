/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.coupon;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcAdditionalDataRequiredException;
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.representations.EntryMethodData;
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.entities.requests.FieldRequest;
/*     */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.requests.FieldLiverpoolRequest;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import java.util.ArrayList;
/*     */ import java.util.List;
/*     */ import org.apache.log4j.Logger;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ValidateCouponGravtyRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*  29 */   private static final Logger logger = Logger.getLogger(ValidateCouponRule.class);
/*     */   
/*     */   protected String doIt(Context context) {
/*  32 */     (new ContextAssertions(context)).mandatory("session", OperatorSession.class)
/*  33 */       .mandatory("storeOptions", StoreLiverpoolOptions.class);
/*     */     
/*  35 */     OperatorSession session = (OperatorSession)context.get("session");
/*  36 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*  37 */     boolean isCuponGravity = context.getBool("isCuponGravity", false);
/*  38 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*  39 */     if (isCuponGravity && context.get("itemEntryMethod") != null && context
/*  40 */       .getString("itemBarcode") != null && context
/*  41 */       .get("itemEntryMethod").equals(EntryMethodData.SCNR)) {
/*  42 */       String itemBarcode = context.getString("itemBarcode");
/*  43 */       if (itemBarcode.length() == 28 && storeOptions != null && storeOptions.isLoyaltyGRAVTY()) {
/*  44 */         context.put("isCuponGravity", Boolean.FALSE);
/*  45 */         isCuponGravity = false;
/*     */       } 
/*     */     } 
/*  48 */     if (!isCuponGravity && context.get("availableCouponGRAVTY") == null) {
/*  49 */       return null;
/*     */     }
/*     */     
/*  52 */     if (isCuponGravity && ticket.getTxItems().size() == 0) {
/*  53 */       throw BcBusinessExceptionFactory.create(11275);
/*     */     }
/*     */     
/*  56 */     if (isCuponGravity) {
/*  57 */       entryMethodScannen(context, session);
/*     */     }
/*     */     
/*  60 */     if (context.get("couponGRAVTY") == null) {
/*  61 */       return null;
/*     */     }
/*     */     
/*  64 */     List availableOffers = (ArrayList)context.get("availableCouponGRAVTY");
/*  65 */     List usedCoupons = new ArrayList();
/*  66 */     if (ticket.getUsedCouponGravty() != null) {
/*  67 */       for (int i = 0; i < ticket.getUsedCouponGravty().size(); i++) {
/*  68 */         if (((String)ticket.getUsedCouponGravty().get(i)).equals(context.get("couponGRAVTYOfferId"))) {
/*  69 */           logger.debug("el cupon GRAVITY " + ticket.getUsedCouponGravty().get(i).toString() + " ya se utilizo en esta transaccion");
/*  70 */           throw BcBusinessExceptionFactory.create(11480);
/*     */         } 
/*     */       } 
/*     */     }
/*     */     
/*  75 */     if (availableOffers != null) {
/*  76 */       boolean availableCoupon = false;
/*  77 */       for (int i = 0; i < availableOffers.size(); i++) {
/*  78 */         if (availableOffers.get(i).toString().equals(context.get("couponGRAVTYOfferId"))) {
/*  79 */           availableCoupon = true;
/*  80 */           if (ticket.getUsedCouponGravty() != null) {
/*  81 */             usedCoupons.addAll(ticket.getUsedCouponGravty());
/*     */           }
/*  83 */           usedCoupons.add(context.get("couponGRAVTYOfferId"));
/*     */         } 
/*     */       } 
/*     */       
/*  87 */       if (availableCoupon) {
/*  88 */         context.put("isGravty", Boolean.TRUE);
/*     */ 
/*     */         
/*  91 */         ticket.setGravty(true);
/*  92 */         if (context.get("couponGRAVTYMemberId") != null) {
/*  93 */           ticket.setCouponGravtyMember(context.get("couponGRAVTYMemberId").toString());
/*     */         }
/*  95 */         if (context.get("couponGRAVTYOfferId") != null) {
/*  96 */           ticket.setCouponGravtyOffer(context.get("couponGRAVTYOfferId").toString());
/*     */         }
/*  98 */         if (context.get("hBitSourceGenerated") != null) {
/*  99 */           ticket.setCouponGravtyHBitGenerated(context.get("hBitSourceGenerated").toString());
/*     */         }
/* 101 */         ticket.setUsedCouponGravty(usedCoupons);
/* 102 */         context.put("transaction", ticket);
/*     */       } else {
/*     */         
/* 105 */         throw BcBusinessExceptionFactory.create(11679);
/*     */       } 
/*     */     } 
/*     */     
/* 109 */     return null;
/*     */   }
/*     */ 
/*     */   
/*     */   private void entryMethodScannen(Context ctx, OperatorSession session) {
/* 114 */     String gravityCupon = (String)ctx.get("scannedCuponGravity");
/* 115 */     EntryMethodData entryMethod = (EntryMethodData)ctx.get("scannedCodeEntryMethod");
/*     */     
/* 117 */     if (gravityCupon == null) {
/*     */       try {
/* 119 */         (new ContextAssertions(ctx)).mandatory("scannedCuponGravity", EntryMethodData.class);
/* 120 */       } catch (Exception e) {
/* 121 */         FieldLiverpoolRequest fieldRequest = new FieldLiverpoolRequest("scannedCuponGravity", "dataType", "", "scannedCuponGravity");
/*     */ 
/*     */         
/* 124 */         List activeDevice = new ArrayList();
/* 125 */         activeDevice.add(EntryMethodData.SCNR.toString());
/* 126 */         fieldRequest.putAdditionalInformation("activeDevice", activeDevice);
/* 127 */         fieldRequest.putAdditionalInformation("additionalEntryMethod", "scannedCodeEntryMethod");
/* 128 */         session.addFieldRequest((FieldRequest)fieldRequest);
/* 129 */         throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*     */       } 
/*     */     }
/* 132 */     if (!EntryMethodData.SCNR.is(entryMethod)) {
/* 133 */       throw BcBusinessExceptionFactory.create(11155);
/*     */     }
/* 135 */     if (gravityCupon != null && (gravityCupon
/* 136 */       .length() == 28 || gravityCupon
/* 137 */       .length() == 42)) {
/*     */ 
/*     */       
/* 140 */       if (gravityCupon.length() == 42) {
/* 141 */         ctx.put("itemEntryMethod", ctx.get("scannedCodeEntryMethod"));
/* 142 */         ctx.remove("scannedCodeEntryMethod");
/* 143 */         ctx.remove("isCuponGravity");
/* 144 */         ctx.remove("scannedCuponGravity");
/*     */       } 
/*     */       
/* 147 */       ctx.put("itemBarcode", gravityCupon);
/*     */     } else {
/* 149 */       throw BcBusinessExceptionFactory.create(11512, new Object[0]);
/*     */     } 
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\coupon\ValidateCouponGravtyRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */