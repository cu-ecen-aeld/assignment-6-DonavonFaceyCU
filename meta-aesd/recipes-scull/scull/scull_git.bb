# Recipe created by recipetool
# This is the basis of a recipe and may need further editing in order to be fully functional.
# (Feel free to remove these comments when editing.)

# WARNING: the following LICENSE and LIC_FILES_CHKSUM values are best guesses - it is
# your responsibility to verify that the values are complete and correct.
#
# The following license files were not able to be identified and are
# represented as "Unknown" below, you will need to check them yourself:
#   LICENSE
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = "git://git@github.com/cu-ecen-aeld/assignment-7-DonavonFaceyCU.git;branch=main;protocol=ssh \
           file://0001-Modified-makefile-for-Yocto.patch \
           "

# Modify these as desired
PV = "1.0+git${SRCPV}"
SRCREV = "5f22dd3303073381988e2254beb4fa31c90ca66c"

# This sets your staging directory based on WORKDIR, where WORKDIR is defined at 
# https://docs.yoctoproject.org/ref-manual/variables.html?highlight=workdir#term-WORKDIR
# We reference the "server" directory here to build from the "server" directory
# in your assignments repo
S = "${WORKDIR}/git"

inherit module

# TODO: Add the aesdsocket application and any other files you need to install
# See https://git.yoctoproject.org/poky/plain/meta/conf/bitbake.conf?h=kirkstone
FILES:${PN} += "${base_bindir}/scull_load \
		${base_bindir}/scull_unload \
		${base_bindir}/module_load \
		${base_bindir}/module_unload \
		${sysconfdir}/init.d/S98lddmodules \
		$/lib/modules/${KERNEL_VERSION}/hello.ko \
		$/lib/modules/${KERNEL_VERSION}/faulty.ko \
		$/lib/modules/${KERNEL_VERSION}/scull.ko \
		"
# TODO: customize these as necessary for any libraries you need for your application
# (and remove comment)
TARGET_LDFLAGS += "-pthread -lrt"

inherit update-rc.d
INITSCRIPT_PACKAGES = "${PN}"
INITSCRIPT_NAME:${PN} = "S98lddmodules"

do_configure () {
	:
}

do_compile() {
    bbnote "Copying kernel compatibility headers..."
    cp ${S}/include/access_ok_version.h ${S}/scull/
    cp ${S}/include/proc_ops_version.h ${S}/scull/
    cp ${S}/include/access_ok_version.h ${S}/misc-modules/
    cp ${S}/include/proc_ops_version.h ${S}/misc-modules/

    # Build each module using the kernel build system
    MODULES="scull misc-modules"
    for mod in ${MODULES}; do
        bbnote "Building kernel module ${mod}..."
        oe_runmake -C ${STAGING_KERNEL_DIR} M=${S}/${mod} modules || bbfatal "Failed to build module ${mod}"
    done
}

do_install () {
	# TODO: Install your binaries/scripts here.
	# Be sure to install the target directory with install -d first
	# Yocto variables ${D} and ${S} are useful here, which you can read about at 
	# https://docs.yoctoproject.org/ref-manual/variables.html?highlight=workdir#term-D
	# and
	# https://docs.yoctoproject.org/ref-manual/variables.html?highlight=workdir#term-S
	# See example at https://github.com/cu-ecen-aeld/ecen5013-yocto/blob/ecen5013-hello-world/meta-ecen5013/recipes-ecen5013/ecen5013-hello-world/ecen5013-hello-world_git.bb

	install -d ${D}${sysconfdir}/init.d
	install -m 0755 ${S}/init ${D}${sysconfdir}/init.d/S98lddmodules
	
	install -d ${D}${base_bindir}
	install -m 0755 ${S}/scull/scull_load ${D}${base_bindir}/
	install -m 0755 ${S}/scull/scull_unload ${D}${base_bindir}/
	install -m 0755 ${S}/misc-modules/module_load ${D}${base_bindir}/
	install -m 0755 ${S}/misc-modules/module_unload ${D}${base_bindir}/
	
	install -d ${D}/lib/modules/${KERNEL_VERSION}/
	install -m 0755 ${S}/scull/scull.ko ${D}/lib/modules/${KERNEL_VERSION}/
	install -m 0755 ${S}/misc-modules/hello.ko ${D}/lib/modules/${KERNEL_VERSION}/
	install -m 0755 ${S}/misc-modules/faulty.ko ${D}/lib/modules/${KERNEL_VERSION}/

	
}
