/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.coupon;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.core.helpers.ContextAssertions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.CrmCouponDilisa;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.DilisaCoupon;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.text.SimpleDateFormat;
/*     */ import java.util.Calendar;
/*     */ import java.util.Iterator;
/*     */ import java.util.List;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ import org.slf4j.Logger;
/*     */ import org.slf4j.LoggerFactory;
/*     */ 
/*     */ 
/*     */ 
/*     */ public class BuildCrmDilisaCouponRule
/*     */   extends AbstractBuildCrmCouponRule
/*     */ {
/*  23 */   static Logger logger = LoggerFactory.getLogger(BuildCrmDilisaCouponRule.class);
/*     */   
/*     */   protected String doIt(Context context) {
/*     */     try {
/*  27 */       (new ContextAssertions(context)).mandatory("transaction", TicketLiverpool.class)
/*  28 */         .mandatory("storeOptions", StoreLiverpoolOptions.class);
/*  29 */     } catch (Exception e) {
/*  30 */       return null;
/*     */     } 
/*     */     
/*  33 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*  34 */     StoreLiverpoolOptions so = (StoreLiverpoolOptions)context.get("storeOptions");
/*     */ 
/*     */ 
/*     */ 
/*     */     
/*  39 */     if (ticket != null && (ticket.getCancelFlag() == null || !ticket.getCancelFlag().booleanValue())) {
/*     */       
/*  41 */       List crmDilisaCoupons = ticket.getCrmDilisaPromotions();
/*  42 */       if (crmDilisaCoupons != null && crmDilisaCoupons.size() > 0) {
/*     */         
/*  44 */         DilisaCoupon dilisaCoupon = getDilisaCoupon(ticket, so);
/*     */         
/*  46 */         ticket.setCouponName(dilisaCoupon.getName());
/*     */         
/*  48 */         int couponCount = 0;
/*  49 */         Iterator i = crmDilisaCoupons.iterator();
/*  50 */         while (i.hasNext()) {
/*  51 */           couponCount++;
/*  52 */           CrmCouponDilisa coupon = i.next();
/*  53 */           coupon.setDilisaAccount(dilisaCoupon.getDilisaAccount());
/*  54 */           calculateCouponBarcode(coupon, ticket, couponCount, so);
/*     */         } 
/*     */       } 
/*     */     } 
/*  58 */     return null;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   protected void calculateCouponBarcode(CrmCouponDilisa coupon, TicketLiverpool ticket, int couponCount, StoreLiverpoolOptions so) {
/*  64 */     String expirationDate = "";
/*  65 */     if (coupon.getValidDays() != null && coupon.getValidDays().length() > 0 && 
/*  66 */       StringUtils.isNumeric(coupon.getValidDays()) && Integer.parseInt(coupon.getValidDays()) > 0) {
/*  67 */       Calendar calendar = Calendar.getInstance();
/*  68 */       SimpleDateFormat sdf = new SimpleDateFormat("yyMMdd");
/*  69 */       calendar.set(6, calendar
/*  70 */           .get(6) + Integer.parseInt(coupon.getValidDays()));
/*     */       
/*  72 */       expirationDate = sdf.format(calendar.getTime());
/*     */     } 
/*     */ 
/*     */     
/*  76 */     String couponInitNumber = "9999";
/*  77 */     if (so.getCrmCouponId() != null && so.getCrmCouponId().length() > 0) {
/*  78 */       couponInitNumber = so.getCrmCouponId();
/*     */     }
/*     */     
/*  81 */     String dilisaAccount = "";
/*     */     
/*  83 */     if (coupon.getDilisaAccount() != null) {
/*  84 */       dilisaAccount = coupon.getDilisaAccount();
/*     */     }
/*  86 */     String couponId = "";
/*  87 */     if (coupon.getCouponId() != null) {
/*  88 */       couponId = coupon.getCouponId();
/*     */     }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/*  98 */     String couponString = StringUtils.leftPad(couponInitNumber, 4, "0") + StringUtils.leftPad(ticket.getStoreCode(), 4, "0") + StringUtils.leftPad(ticket.getTerminalCode(), 3, "0") + StringUtils.leftPad(ticket.getTransactionID().getTransactionNumber().toString(), 4, "0") + StringUtils.leftPad(dilisaAccount, 16, "0") + couponCount + StringUtils.leftPad(couponId, 3, "0") + StringUtils.leftPad(expirationDate, 6, "0");
/*  99 */     logger.debug(":CUPON:" + couponString);
/* 100 */     couponString = Util.agregarDigitoCRM(couponString);
/* 101 */     coupon.setCouponBarCode(couponString);
/* 102 */     logger.debug(":CUPON:" + coupon.getCouponBarCode());
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\coupon\BuildCrmDilisaCouponRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */