package com.hiti.printerprotocol.printercommand;

import com.hiti.printerprotocol.printercommand.BasicCommand;
import com.hiti.printerprotocol.printercommand.PrintSend;
import java.util.ArrayList;

/* loaded from: classes.dex */
public interface ICommand {

    /* loaded from: classes.dex */
    public enum Error {
        Error_recovery_fail,
        Error_Get_info_fail,
        Error_Clean_Mode_fail,
        Error_Get_Security_info_fail,
        Error_Set_Security_info_fail,
        Error_Set_wifi_mode_fail,
        Error_Set_auto_power_off_fail,
        Error_Printer_timeout_fail,
        Error_Get_album_Id_fail,
        Error_Eject_Paper_Jam,
        Error_Get_album_name_and_numbers_of_photo_fail,
        Error_Get_thumbnail_fail,
        Error_Get_image_fail,
        Error_Printer_Model_Not_Match,
        Error_printer_error,
        Error_firmware_check_sum_fail,
        Error_firmware_same_version_fail,
        Error_firmware_update_fail,
        Step_send_Photo_done,
        Error_send_photo_error,
        Error_check_sdcard_fail
    }

    /* loaded from: classes.dex */
    public interface IAlbum extends IList {
        void onGetAlbumIdListFinished(ArrayList<Job> arrayList);

        void onGetAlbumInfoFinished(Job job);
    }

    /* loaded from: classes.dex */
    public interface IBasic {
        void onCheckSdCardPlugged(Job job, String str);

        void onErrorResponse(Error error, String str);

        void onShowWaitingDialog(boolean z);
    }

    /* loaded from: classes.dex */
    public interface IList extends IPrinter {
        void onFetchImageRatio(float f);

        void onGetThumbnailFinished(Job job, boolean z);

        void onGetThumbnailIdListFinished(ArrayList<Job> arrayList);
    }

    /* loaded from: classes.dex */
    public interface IPrinter extends IBasic {
        void onCleanDone();

        void onEjectPaperJamDone();

        void onGetInfoResult(BasicCommand.InfoType infoType, String str);

        void onGetOriginalImageFinished(Job job);

        void onGetPrinterStatusFinished(JobStatus jobStatus, int i, String str);

        void onGetUnCleanNumber(int i);

        void onRecoveryFinished(Job job);

        void onSendPhotoFinished(int i, Error error);
    }

    /* loaded from: classes.dex */
    public interface ISend {
        void printDone(int i, int i2, int i3);

        void showError(PrintSend.Step step, String str);

        void showProgressBar(boolean z);

        void showStatus(PrintSend.Step step, String str);

        void stop();
    }

    /* loaded from: classes.dex */
    public interface ISetting extends IBasic {
        void getSettingInfo(String str, String str2, int i);

        void setAutoPowerOffDone();

        void setSecurityInfoDone(String str, String str2);

        void setWifiModeDone(String str, String str2);

        void showUpdateFirmwareProgress(int i);

        void updateFirmwareSentDone();
    }

    /* loaded from: classes.dex */
    public enum JobStatus {
        Busy,
        Idle,
        Killed
    }
}
