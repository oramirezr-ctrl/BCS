/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.operations.base.AbstractRule;
/*    */ import com.synthesis.bridge.bcore.operations.base.Rule;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.rules.transactions.helper.SendTLOGHelper;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*    */ 
/*    */ public class ValidatePendingTLOGRule
/*    */   extends AbstractRule
/*    */   implements Rule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 15 */     (new ContextAssertions(context)).mandatory("storeOptions", StoreLiverpoolOptions.class);
/*    */     
/* 17 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*    */     
/* 19 */     if (!storeOptions.isLaboratoryStore())
/*    */     {
/* 21 */       SendTLOGHelper.getCurrent(context).reviewPendingFiles();
/*    */     }
/*    */     
/* 24 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\ValidatePendingTLOGRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */