/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.version;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.operations.base.Rule;
/*    */ import com.synthesis.bridge.liverpool.bcore.helper.eic.helper.ConfiguratorHelperGSA;
/*    */ import com.synthesis.bridge.liverpool.bcore.xml.helper.XMLVersionLiverpoolConfigurator;
/*    */ 
/*    */ public class InitializeVersionRule
/*    */   extends BusinessAbstractRule
/*    */   implements Rule {
/*    */   protected String doIt(Context arg0) {
/* 13 */     XMLVersionLiverpoolConfigurator versionConf = (XMLVersionLiverpoolConfigurator)ConfiguratorHelperGSA.getInstance().getConfig("VERSION");
/* 14 */     if (versionConf != null && versionConf.versionXML != null && versionConf.versionXML
/*    */       
/* 16 */       .getMyVersion() == null) {
/* 17 */       versionConf.generateVersion();
/*    */     }
/* 19 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\version\InitializeVersionRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */