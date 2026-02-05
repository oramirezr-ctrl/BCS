/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.entry;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.representations.EntryMethodData;
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*    */ import org.slf4j.Logger;
/*    */ import org.slf4j.LoggerFactory;
/*    */ 
/*    */ public class ReadScannerMessageRule
/*    */   extends BusinessAbstractRule
/*    */ {
/* 14 */   Logger logger = LoggerFactory.getLogger(ReadScannerMessageRule.class);
/*    */ 
/*    */   
/*    */   protected String doIt(Context context) {
/* 18 */     (new ContextAssertions(context)).optional("entryMethod", EntryMethodData.class);
/*    */     
/* 20 */     EntryMethodData inputType = (EntryMethodData)context.get("entryMethod");
/*    */     
/* 22 */     if (inputType != null && 
/* 23 */       inputType.is(EntryMethodData.SCNR)) {
/* 24 */       String inputCode = (String)context.get("account");
/* 25 */       InputMessageLiverpoolDTO scannerDTO = new InputMessageLiverpoolDTO();
/* 26 */       if (scannerDTO != null) {
/* 27 */         this.logger.debug("NAPSEMEX-4036 scannerDTO: " + scannerDTO.toString());
/*    */       }
/*    */       
/* 30 */       if (inputCode != null && !inputCode.equalsIgnoreCase("")) {
/* 31 */         this.logger.debug("NAPSEMEX-4036 inputcode scanned: " + inputCode);
/* 32 */         if (inputCode.length() == 14) {
/* 33 */           inputCode = inputCode + "01";
/*    */         }
/*    */       } 
/* 36 */       scannerDTO.setAccount(inputCode);
/* 37 */       context.put("cardPaymentResponseDto", scannerDTO);
/*    */     } 
/*    */     
/* 40 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\entry\ReadScannerMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */