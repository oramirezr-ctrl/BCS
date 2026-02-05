/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.coupon;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import java.util.Date;
/*    */ import org.apache.log4j.Logger;
/*    */ import org.json.simple.JSONObject;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class CancelledCouponGRAVTYRule
/*    */   extends BusinessAbstractRule
/*    */ {
/* 17 */   private static final Logger logger = Logger.getLogger(ValidateCouponRule.class);
/*    */ 
/*    */   
/*    */   protected String doIt(Context context) {
/* 21 */     JSONObject cancelledCouponArray = new JSONObject();
/*    */     
/*    */     try {
/* 24 */       cancelledCouponArray.put("h_member_id", "WZAZPF3");
/* 25 */       cancelledCouponArray.put("h_bit_date", new Date());
/* 26 */       cancelledCouponArray.put("h_sponsor_id", new Integer(1));
/* 27 */       cancelledCouponArray.put("h_bit_category", "CANCELLATION");
/* 28 */       cancelledCouponArray.put("h_bit_type", "REVERSAL");
/* 29 */       cancelledCouponArray.put("h_bit_source", "POS");
/* 30 */       cancelledCouponArray.put("h_program_id", new Integer(106));
/* 31 */       cancelledCouponArray.put("cancel_bit_id", "1R57P6FSC8XJH26MECVG3G4AJH");
/* 32 */     } catch (Exception e) {
/* 33 */       logger.error(e);
/*    */     } 
/*    */ 
/*    */     
/* 37 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\coupon\CancelledCouponGRAVTYRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */